package com.wvdpocket;
import org.junit.Test;
import static org.junit.Assert.*;
public class CombatResourceTextParserTest {
 @Test public void simplifiedChinese() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("意志力：72/100\\n再起之火：2/3");
  assertEquals(Integer.valueOf(72),s.willpowerCurrent); assertEquals(Integer.valueOf(100),s.willpowerMax); assertEquals(Integer.valueOf(2),s.reigniteCurrent);
 }
 @Test public void traditionalChineseAndFullWidthSlash() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("意志力 90／110 再起之火 3");
  assertEquals(Integer.valueOf(90),s.willpowerCurrent); assertEquals(Integer.valueOf(110),s.willpowerMax); assertEquals(Integer.valueOf(3),s.reigniteCurrent);
 }
 @Test public void japaneseLabels() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("いしりょく 30/90 再起の火：1");
  assertEquals(Integer.valueOf(30),s.willpowerCurrent); assertEquals(Integer.valueOf(1),s.reigniteCurrent);
 }
 @Test public void fullWidthDigits() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("意志力：７２／１００ 再起之火：２");
  assertEquals(Integer.valueOf(72),s.willpowerCurrent); assertEquals(Integer.valueOf(2),s.reigniteCurrent);
 }
 @Test public void invalidCapsAndBalancesAreUnknown() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("意志力 101/100 再起之火 4");
  assertFalse(s.hasWillpower()); assertFalse(s.hasReignite());
  assertFalse(CombatResourceTextParser.parse("意志力 40/120").hasWillpower());
 }
 @Test public void reigniteDenominatorMustBeThree() {
  assertFalse(CombatResourceTextParser.parse("再起之火 2/4").hasReignite());
  assertTrue(CombatResourceTextParser.parse("再起之火 2/3").hasReignite());
 }
 @Test public void conflictingDuplicateReadingsBecomeUnknown() {
  CombatResourceTextParser.Snapshot s=CombatResourceTextParser.parse("意志力 70/100\\n意志力 80/100\\n再起之火 1\\n再起之火 2");
  assertFalse(s.hasWillpower()); assertFalse(s.hasReignite());
 }
 @Test public void negativeAndMalformedNumbersAreNotPartiallyAccepted() {
  assertFalse(CombatResourceTextParser.parse("意志力 -1/100").hasWillpower());
  assertFalse(CombatResourceTextParser.parse("意志力 70").hasWillpower());
 }
 @Test public void unrelatedOrMissingTextDoesNotInventValues() {
  assertTrue(CombatResourceTextParser.parse(null).isEmpty());
  assertTrue(CombatResourceTextParser.parse("战斗开始！攻击！").isEmpty());
 }
}