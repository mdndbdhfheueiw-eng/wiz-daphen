package com.wvdpocket;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Name-to-catalog identity matching. It never invents or claims a game-native item ID. */
public final class ItemIdentityResolver {
    public enum Status { MATCHED, AMBIGUOUS, NOT_FOUND }
    public static final double AUTO_MATCH_THRESHOLD = 1.0d;
    public static final double MIN_RUNNER_UP_MARGIN = 0.12d;

    public static final class Candidate {
        public final String internalKey, category, nameZh, nameOriginal, sourceId, verificationStatus;
        public final List<String> verifiedAliases;
        public Candidate(String key, String category, String zh, String original, String sourceId,
                         String verificationStatus, List<String> verifiedAliases) {
            this.internalKey=key; this.category=category; this.nameZh=zh; this.nameOriginal=original;
            this.sourceId=sourceId; this.verificationStatus=verificationStatus;
            this.verifiedAliases=verifiedAliases==null?Collections.<String>emptyList():new ArrayList<>(verifiedAliases);
        }
        public String displayName() {
            if(nameZh!=null&&!nameZh.trim().isEmpty()) return nameZh;
            return nameOriginal==null?internalKey:nameOriginal;
        }
    }
    public static final class RankedCandidate {
        public final Candidate candidate; public final double score; public final String matchedBy;
        RankedCandidate(Candidate c,double s,String m){candidate=c;score=s;matchedBy=m;}
    }
    public static final class Result {
        public final Status status; public final RankedCandidate best; public final double margin;
        public final List<RankedCandidate> ranked;
        Result(Status s,RankedCandidate b,double m,List<RankedCandidate> r){status=s;best=b;margin=m;ranked=Collections.unmodifiableList(r);}
    }
    private ItemIdentityResolver() {}

    public static String normalize(String value) {
        if(value==null)return "";
        String s=Normalizer.normalize(value,Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        StringBuilder out=new StringBuilder();
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(Character.isLetterOrDigit(c))out.append(c);
        }
        return out.toString();
    }

    public static Result resolve(String query,List<Candidate> candidates) {
        String q=normalize(query);
        if(q.isEmpty()||candidates==null||candidates.isEmpty())
            return new Result(Status.NOT_FOUND,null,0d,new ArrayList<RankedCandidate>());
        List<RankedCandidate> ranked=new ArrayList<>();
        for(Candidate c:candidates){
            if(c==null||c.internalKey==null||c.internalKey.trim().isEmpty())continue;
            RankedCandidate best=null;
            best=choose(best,score(q,c.nameZh,"canonical_zh"));
            best=choose(best,score(q,c.nameOriginal,"canonical_original"));
            for(String alias:c.verifiedAliases)best=choose(best,score(q,alias,"user_verified_alias"));
            if(best!=null)ranked.add(new RankedCandidate(c,best.score,best.matchedBy));
        }
        Collections.sort(ranked,new Comparator<RankedCandidate>(){
            @Override public int compare(RankedCandidate a,RankedCandidate b){return Double.compare(b.score,a.score);}
        });
        if(ranked.isEmpty())return new Result(Status.NOT_FOUND,null,0d,ranked);
        RankedCandidate top=ranked.get(0);
        if(top.score<0.65d)return new Result(Status.NOT_FOUND,null,0d,ranked);
        double second=ranked.size()>1?ranked.get(1).score:0d;
        double margin=top.score-second;
        if(top.score>=AUTO_MATCH_THRESHOLD&&margin>=MIN_RUNNER_UP_MARGIN)
            return new Result(Status.MATCHED,top,margin,ranked);
        return new Result(Status.AMBIGUOUS,top,margin,ranked);
    }

    private static RankedCandidate choose(RankedCandidate current,RankedCandidate next){
        if(next==null)return current;
        return current==null||next.score>current.score?next:current;
    }
    private static RankedCandidate score(String query,String label,String evidence){
        String n=normalize(label);if(n.isEmpty())return null;
        double s;
        if(query.equals(n))s="user_verified_alias".equals(evidence)?1.15d:1d;
        else if(query.length()>=3&&(n.contains(query)||query.contains(n)))s=0.92d;
        else {
            int distance=levenshtein(query,n);
            int denominator=Math.max(query.length(),n.length());
            s=denominator==0?0d:1d-((double)distance/(double)denominator);
        }
        return s<=0d?null:new RankedCandidate(null,s,evidence);
    }
    private static int levenshtein(String a,String b){
        int[] prev=new int[b.length()+1],curr=new int[b.length()+1];
        for(int j=0;j<=b.length();j++)prev[j]=j;
        for(int i=1;i<=a.length();i++){
            curr[0]=i;
            for(int j=1;j<=b.length();j++){
                int cost=a.charAt(i-1)==b.charAt(j-1)?0:1;
                curr[j]=Math.min(Math.min(curr[j-1]+1,prev[j]+1),prev[j-1]+cost);
            }
            int[] swap=prev;prev=curr;curr=swap;
        }
        return prev[b.length()];
    }
}
