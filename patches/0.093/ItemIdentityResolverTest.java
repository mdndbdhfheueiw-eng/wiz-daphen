package com.wvdpocket;

import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import static org.junit.Assert.*;

public class ItemIdentityResolverTest {
    private ItemIdentityResolver.Candidate c(String key,String category,String zh,String jp,String... aliases){
        return new ItemIdentityResolver.Candidate(key,category,zh,jp,"wiki:item","unverified",Arrays.asList(aliases));
    }
    @Test public void nfkcAndPunctuationNormalize(){
        assertEquals("test123",ItemIdentityResolver.normalize(" Ｔｅｓｔ-１２３！ "));
    }
    @Test public void uniqueExactNameMatchesInternalCatalogKey(){
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("治癒の薬",Collections.singletonList(c("item:42","item","治癒の薬","Healing Potion")));
        assertEquals(ItemIdentityResolver.Status.MATCHED,r.status);
        assertEquals("item:42",r.best.candidate.internalKey);
        assertEquals(1d,r.best.score,0d);
    }
    @Test public void verifiedAliasCanMatch(){
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("小回复药",Collections.singletonList(c("item:42","item","治癒の薬","Healing Potion","小回复药")));
        assertEquals(ItemIdentityResolver.Status.MATCHED,r.status);
        assertEquals("user_verified_alias",r.best.matchedBy);
    }
    @Test public void userConfirmedAliasCanDisambiguateDuplicateCanonicalName(){
        ItemIdentityResolver.Candidate confirmed=c("a","item","治疗药","", "治疗药水");
        ItemIdentityResolver.Candidate other=c("b","material","治疗药水","");
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("治疗药水",Arrays.asList(confirmed,other));
        assertEquals(ItemIdentityResolver.Status.MATCHED,r.status);
        assertEquals("a",r.best.candidate.internalKey);
        assertEquals("user_verified_alias",r.best.matchedBy);
    }
    @Test public void sameNameAcrossCategoriesIsAmbiguous(){
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("魔石",Arrays.asList(c("item:a","item","魔石",""),c("material:b","material","魔石","")));
        assertEquals(ItemIdentityResolver.Status.AMBIGUOUS,r.status);
        assertEquals(0d,r.margin,0d);
    }
    @Test public void unknownNameDoesNotGuess(){
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("完全不存在的道具",Collections.singletonList(c("item:1","item","回复药","Potion")));
        assertEquals(ItemIdentityResolver.Status.NOT_FOUND,r.status);
    }
    @Test public void fuzzyNearTieIsNotAutoMatched(){
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("治疗药水",Arrays.asList(c("a","item","治疗药剂",""),c("b","item","治疗药水剂","")));
        assertNotEquals(ItemIdentityResolver.Status.MATCHED,r.status);
    }
    @Test public void missingNativeIdDoesNotBlockInternalIdentity(){
        ItemIdentityResolver.Candidate c=c("item:名称:无原始ID","item","测试道具","",new String[0]);
        ItemIdentityResolver.Result r=ItemIdentityResolver.resolve("测试道具",Collections.singletonList(c));
        assertEquals(ItemIdentityResolver.Status.MATCHED,r.status);
        assertEquals("item:名称:无原始ID",r.best.candidate.internalKey);
    }
}
