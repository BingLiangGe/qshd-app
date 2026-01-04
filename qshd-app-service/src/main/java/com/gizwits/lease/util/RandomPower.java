package com.gizwits.lease.util;


import com.gizwits.lease.enums.PrizeEnum;

import java.util.ArrayList;
import java.util.List;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * @author : doctor.yang
 * @describe :
 * @date : 2019-11-03 19:29:45
 */
public class RandomPower {

    private TreeMap<Double, String> weightMap = new TreeMap<Double, String>();

    public RandomPower(List<PrizeEnum> prizeEnums) {
        for (PrizeEnum pe : prizeEnums) {
            double lastWeight = this.weightMap.size() == 0 ? 0 : this.weightMap.lastKey().doubleValue();
            this.weightMap.put(pe.getNum() + lastWeight, pe.name());
        }
    }

    public RandomPower() {

        List<PrizeEnum> prizeEnums = new ArrayList<>();
//        prizeEnums.add(PrizeEnum.ONE);
//        prizeEnums.add(PrizeEnum.TWO);
        prizeEnums.add(PrizeEnum.THREE);
        prizeEnums.add(PrizeEnum.FOUR);
        prizeEnums.add(PrizeEnum.FIVE);

        for (PrizeEnum pe : prizeEnums) {
            double lastWeight = this.weightMap.size() == 0 ? 0 : this.weightMap.lastKey().doubleValue();
            this.weightMap.put(pe.getNum() + lastWeight, pe.name());
        }
    }

    public String doSelect() {
        double randomWeight = this.weightMap.lastKey() * Math.random();
        SortedMap<Double, String> tailMap = this.weightMap.tailMap(randomWeight, false);
        return this.weightMap.get(tailMap.firstKey());
    }
}
