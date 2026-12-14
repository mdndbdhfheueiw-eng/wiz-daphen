package com.wvdpocket;

import android.content.Context;
import org.json.JSONObject;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Imports public HuijiWiki data tables, retaining raw cells and source URL. */
public final class WikiCatalogSync {
    public static final class Source { public final String category,title,url; Source(String c,String t,String u){category=c;title=t;url=u;} }
    public static final Source[] SOURCES={
        new Source("equipment","Data:Equipment.tabx","https://wizdaphne.huijiwiki.com/wiki/Data:Equipment.tabx"),
        new Source("equipment_enhanced","Data:EquipmentEnhanced.tabx","https://wizdaphne.huijiwiki.com/wiki/Data:EquipmentEnhanced.tabx"),
        new Source("equipment_skill","Data:EquipmentSkill.tabx","https://wizdaphne.huijiwiki.com/wiki/Data:EquipmentSkill.tabx"),
        new Source("item","Data:Item.tabx","https://wizdaphne.huijiwiki.com/wiki/Data:Item.tabx")
    };
    private WikiCatalogSync(){}
    public static int syncPage(Context context,Source source)throws IOException{
        Document doc=Jsoup.connect(source.url).userAgent("WVDPocket/0.054 (wiki catalog importer)").timeout(25000).maxBodySize(0).get();
        WikiCatalogStore store=new WikiCatalogStore(context);String sourceId=source.category+"|"+source.url;int imported=0;
        try{
            store.saveSource(sourceId,source.title,source.url,"HuijiWiki community data; not official game data; requires verification before automation");
            for(Element table:doc.select("table")){
                Elements rows=table.select("tr");int headerIndex=-1;List<String> headers=new ArrayList<>();
                for(int i=0;i<rows.size();i++){List<String> cells=cells(rows.get(i));if(isHeader(source.category,cells)){headerIndex=i;headers=cells;break;}}
                if(headerIndex<0)continue;
                for(int i=headerIndex+1;i<rows.size();i++){
                    List<String> values=cells(rows.get(i));if(values.size()<headers.size())continue;
                    JSONObject raw=new JSONObject();Map<String,String> map=new HashMap<>();
                    try{for(int j=0;j<headers.size();j++){String key=headers.get(j),val=values.get(j);map.put(key,val);raw.put(key,val);}}catch(Exception ignored){continue;}
                    String zh=source.category.equals("item")?map.get("name"):map.get("n");String original=map.get("njp");
                    if(zh==null||zh.trim().isEmpty()||isTypeRow(zh))continue;
                    String identity=map.get("id");if(identity==null||identity.isEmpty())identity=map.get("i");if(identity==null||identity.isEmpty())identity=zh;
                    String level=source.category.equals("equipment")?map.get("t"):map.get("lv");
                    String entryId=source.category+":"+identity+":"+zh+(level==null?"":":"+level);
                    String payload=raw.toString();
                    if(source.category.equals("equipment")){try{payload=EquipmentDataMapper.map(map).toString();}catch(Exception mappingError){throw new IOException("Invalid equipment row mapping",mappingError);}}
                    store.upsertEntry(entryId,source.category,zh,original,payload,sourceId);imported++;
                }
            }
        }finally{store.close();}
        if(imported==0)throw new IOException("No matching data rows found for "+source.title+"; page layout may have changed");
        return imported;
    }
    private static List<String> cells(Element row){List<String> out=new ArrayList<>();for(Element cell:row.select("th,td"))out.add(cell.text().trim());return out;}
    private static boolean isHeader(String category,List<String> c){
        if(category.equals("equipment"))return c.contains("id")&&c.contains("n")&&c.contains("njp")&&c.contains("cate");
        if(category.equals("equipment_enhanced")||category.equals("equipment_skill"))return c.contains("n")&&c.size()>=2;
        if(category.equals("item"))return c.contains("id")&&c.contains("name")&&c.contains("cate");
        return false;
    }
    private static boolean isTypeRow(String s){return s.equals("字符串")||s.equals("数字")||s.equals("数值")||s.equals("n");}
}
