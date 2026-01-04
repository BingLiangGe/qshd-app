package com.gizwits.lease.util;

import com.baomidou.mybatisplus.mapper.Wrapper;
import com.baomidou.mybatisplus.service.IService;
import com.gizwits.lease.china.service.ChinaAreaService;
import com.gizwits.lease.constant.SexType;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * Description:
 * User: yinhui
 * Date: 2018-02-28
 */
public class RandomUtils {

    @Autowired
    private ChinaAreaService chinaAreaService;

    //根据指定长度生成字母和数字的随机数
    //0~9的ASCII为48~57
    //A~Z的ASCII为65~90
    //a~z的ASCII为97~122
    public static String createRandomCharData(int length) {
        StringBuilder sb = new StringBuilder();
        Random rand = new Random();//随机用以下三个随机生成器
        Random randdata = new Random();
        int data = 0;
        for (int i = 0; i < length; i++) {
            int index = rand.nextInt(3);
            //目的是随机选择生成数字，大小写字母
            switch (index) {
                case 0:
                    data = randdata.nextInt(10);//仅仅会生成0~9
                    sb.append(data);
                    break;
                case 1:
                    data = randdata.nextInt(26) + 65;//保证只会产生65~90之间的整数
                    sb.append((char) data);
                    break;
                case 2:
                    data = randdata.nextInt(26) + 97;//保证只会产生97~122之间的整数
                    sb.append((char) data);
                    break;
            }
        }
        String result = sb.toString();
        return result;
    }

    //根据指定长度生成纯数字的随机数
    public static Integer createData(int length) {
        StringBuilder sb = new StringBuilder();
        Random rand = new Random();
        for (int i = 0; i < length; i++) {
            sb.append(rand.nextInt(10));
        }
        String data = sb.toString();
        System.out.println(length + " random data: " + data);
        return Integer.parseInt(data);
    }

    //生成随机数字和字母,
    public static String getStringRandom(int length) {

        String val = "";
        Random random = new Random();

        //参数length，表示生成几位随机数
        for (int i = 0; i < length; i++) {

            String charOrNum = random.nextInt(2) % 2 == 0 ? "char" : "num";
            //输出字母还是数字
            if ("char".equalsIgnoreCase(charOrNum)) {
                //输出是大写字母还是小写字母
                int temp = random.nextInt(2) % 2 == 0 ? 65 : 97;
                val += (char) (random.nextInt(26) + temp);
            } else if ("num".equalsIgnoreCase(charOrNum)) {
                val += String.valueOf(random.nextInt(10));
            }
        }
        return val;
    }

    /**
     * 随机生成手机号码
     */
    private static String[] telFirst = "134,135,180,136,137,182,189,154,183,138,139,181,150,188,151,152,186,157,158,159,155,156,133,153,185,187".split(",");

    public static String getTel() {
        int index = getNum(0, telFirst.length - 1);
        String first = telFirst[index];
        String second = String.valueOf(getNum(1, 888) + 10000).substring(1);
        String thrid = String.valueOf(getNum(1, 9100) + 10000).substring(1);
        return first + second + thrid;
    }

    public static int getNum(int start, int end) {
        return (int) (Math.random() * (end - start + 1) + start);
    }


    private static String firstName = "赵钱孙李周吴郑王冯陈褚卫蒋沈韩杨朱秦尤许何吕施张孔曹严华金魏陶姜戚谢邹喻柏水窦章云苏潘葛奚范彭郎鲁韦昌马苗凤花方俞任袁柳酆鲍史唐费廉岑薛雷贺倪汤滕殷罗毕郝邬安常乐于时傅皮卞齐康伍余元卜顾孟平黄和穆萧尹姚邵湛汪祁毛禹狄米贝明臧计伏成戴谈宋茅庞熊纪舒屈项祝董梁杜阮蓝闵席季麻强贾路娄危江童颜郭梅盛林刁钟徐邱骆高夏蔡田樊胡凌霍虞万支柯咎管卢莫经房裘缪干解应宗宣丁贲邓郁单杭洪包诸左石崔吉钮龚程嵇邢滑裴陆荣翁荀羊於惠甄魏加封芮羿储靳汲邴糜松井段富巫乌焦巴弓牧隗山谷车侯宓蓬全郗班仰秋仲伊宫宁仇栾暴甘钭厉戎祖武符刘姜詹束龙叶幸司韶郜黎蓟薄印宿白怀蒲台从鄂索咸籍赖卓蔺屠蒙池乔阴郁胥能苍双闻莘党翟谭贡劳逄姬申扶堵冉宰郦雍却璩桑桂濮牛寿通边扈燕冀郏浦尚农温别庄晏柴瞿阎充慕连茹习宦艾鱼容向古易慎戈廖庚终暨居衡步都耿满弘匡国文寇广禄阙东殴殳沃利蔚越夔隆师巩厍聂晁勾敖融冷訾辛阚那简饶空曾毋沙乜养鞠须丰巢关蒯相查后江红游竺权逯盖益桓公万俟司马上官欧阳夏侯诸葛闻人东方赫连皇甫尉迟公羊澹台公冶宗政濮阳淳于仲孙太叔申屠公孙乐正轩辕令狐钟离闾丘长孙慕容鲜于宇文司徒司空亓官司寇仉督子车颛孙端木巫马公西漆雕乐正壤驷公良拓拔夹谷宰父谷粱晋楚阎法汝鄢涂钦段干百里东郭南门呼延归海羊舌微生岳帅缑亢况后有琴梁丘左丘东门西门商牟佘佴伯赏南宫墨哈谯笪年爱阳佟第五言福百家姓续";
    private static String girl = "秀娟英华慧巧美娜静淑惠珠翠雅芝玉萍红娥玲芬芳燕彩春菊兰凤洁梅琳素云莲真环雪荣爱妹霞香月莺媛艳瑞凡佳嘉琼勤珍贞莉桂娣叶璧璐娅琦晶妍茜秋珊莎锦黛青倩婷姣婉娴瑾颖露瑶怡婵雁蓓纨仪荷丹蓉眉君琴蕊薇菁梦岚苑婕馨瑗琰韵融园艺咏卿聪澜纯毓悦昭冰爽琬茗羽希宁欣飘育滢馥筠柔竹霭凝晓欢霄枫芸菲寒伊亚宜可姬舒影荔枝思丽 ";
    private static String boy = "伟刚勇毅俊峰强军平保东文辉力明永健世广志义兴良海山仁波宁贵福生龙元全国胜学祥才发武新利清飞彬富顺信子杰涛昌成康星光天达安岩中茂进林有坚和彪博诚先敬震振壮会思群豪心邦承乐绍功松善厚庆磊民友裕河哲江超浩亮政谦亨奇固之轮翰朗伯宏言若鸣朋斌梁栋维启克伦翔旭鹏泽晨辰士以建家致树炎德行时泰盛雄琛钧冠策腾楠榕风航弘";

    /**
     * 返回中文姓名
     */
    private static String name_sex = "3";
    private static String avatar = "https://gss0.baidu.com/9fo3dSag_xI4khGko9WTAnF6hhy/zhidao/pic/item/d058ccbf6c81800a2344d921bd3533fa828b477f.jpg";
    public static String getChineseName() {
        int index = getNum(0, firstName.length() - 1);
        String first = firstName.substring(index, index + 1);
        int sex = getNum(0, 1);
        String str = boy;
        int length = boy.length();
        if (sex == 0) {
            str = girl;
            length = girl.length();
            name_sex = "" + SexType.FEMALE.getCode();
            avatar = "https://gss0.baidu.com/-fo3dSag_xI4khGko9WTAnF6hhy/zhidao/pic/item/fd039245d688d43fd956c1dd711ed21b0ef43b25.jpg";
        } else {
            name_sex = "" + SexType.MALE.getCode();
            avatar = "https://gss0.baidu.com/-4o3dSag_xI4khGko9WTAnF6hhy/zhidao/pic/item/2e2eb9389b504fc2c13ee02ae9dde71190ef6dbf.jpg";
        }
        index = getNum(0, length - 1);
        String second = str.substring(index, index + 1);
        int hasThird = getNum(0, 1);
        String third = "";
        if (hasThird == 1) {
            index = getNum(0, length - 1);
            third = str.substring(index, index + 1);
        }
        System.out.println("name = "+first + second + third);
        return first + second + third;
    }

    public static Map getUserInfo() {
        Map map = new HashMap();
        map.put("name", getChineseName());
        map.put("sex", name_sex);
        map.put("tel", getTel());
        map.put("avatar",avatar);
        return map;
    }

    public static <T> T randomFromDb(IService<T> service, Wrapper<T> wrapper){
        int count = service.selectCount(wrapper);
        if(count>0){
            wrapper.last("limit "+ org.apache.commons.lang.math.RandomUtils.nextInt(count)+",1");
            return service.selectOne(wrapper);
        }else{
            return null;
        }
    }

    /**
     * 生成400个不同的6位随机数
     * @return
     */
    public static Set<Integer> getPinKeyRandom(){
        Set<Integer> result= new LinkedHashSet<Integer>();
        while (result.size() < 400) {
            Integer next = Integer.valueOf(RandomStringUtils.random(6, new char[]{'0','1','2','3','4','5','6', '7', '8', '9'}));
            String temp = next+"";
            if (temp.length()<6){

                continue;
            }
            result.add(next);

        }
        // 初始化数组
//        int[] arr = new int[1000000];
//        for (int i = 0; i < arr.length; i++) {
//            arr[i] = i;
//        }
//        int randomCount = 400;                         // 要生成多少个随机数
//        Random random = new Random();                   // 随机数生成器
//        long startTime = System.currentTimeMillis();    // 计时
//
//        for (int i = 0; i < randomCount; i++) {
//            // 随机挑选
//            int pickIndex = random.nextInt(arr.length - i);
//            // 交换
//            int t = arr[pickIndex];
//            arr[pickIndex] = arr[arr.length - 1 - i];
//            arr[arr.length - 1 - i] = t;
//        }
//        System.out.println("take time: " + (System.currentTimeMillis() - startTime) + " ms");
//        List<Integer> list = new ArrayList<>();
//        for (int i = 0; i < randomCount; i++) {
//            list.add(arr[arr.length - i - 1]);
//        }
//        System.out.println(list.size());
        return result;
    }

    /**
     * 随机指定范围内N个不重复的数
     * 利用HashSet的特征，只能存放不同的值
     *
     * @param min 指定范围最小值
     * @param max 指定范围最大值
     * @param n   随机数个数
     * @param set 随机数结果集
     */
    public static void getPinKeyRandomSet(int min, int max, int n, HashSet<Integer> set) {
        if (n > (max - min) || max < min) {
            return;
        }
        for (int i = 0; i < n; i++) {
            // 调用Math.random()方法
            int num = (int) (Math.random() * (max - min)) + min;
            set.add(num);// 将不同的数存入HashSet中
            if (set.size() == n) {//达到指定大小，退出循环 fix bug
                break;
            }
        }
        int setSize = set.size();
        // 如果存入的数小于指定生成的个数，则调用递归再生成剩余个数的随机数，如此循环，直到达到指定大小
        if (setSize < n) {
            getPinKeyRandomSet(min, max, n, set);// 递归  fix  bug
        }
    }

    

    private static char[] constant =
            {
                    '0','1','2','3','4','5','6','7','8','9',
                    'a','b','c','d','e','f','g','h','i','j','k','l','m','n','o','p','q','r','s','t','u','v','w','x','y','z',
                    'A','B','C','D','E','F','G','H','I','J','K','L','M','N','O','P','Q','R','S','T','U','V','W','X','Y','Z'
            };

    public static String GenerateRandom(int Length) {
        boolean[] flags = new boolean[constant.length];
        String[] chs = new String [Length];

        StringBuilder sb = new StringBuilder ();

        for (int i = 0; i < chs.length; i++) {
            int index;
            do {
                index = (int) (Math.random() * (constant.length));
            } while (flags[index]);// 判断生成的字符是否重复
            sb.append (String.valueOf (constant[index]));
            flags[index] = true;
        }

        return sb.toString ();
    }

    /**
     *
     * @param length  生成的字符串的长度
     * @param mum  生成个数
     * @param set
     */
    public static void generateCabinetPasswordList(int length,int mum, HashSet<String> set) {


        for (int i = 0; i < mum; i++) {
            // 调用Math.random()方法
            String   randomStr  = GenerateRandom (length);
            set.add(randomStr);// 将不同的数存入HashSet中
            if (set.size() == mum) {//达到指定大小，退出循环 fix bug
                break;
            }
        }
        int setSize = set.size();
        // 如果存入的数小于指定生成的个数，则调用递归再生成剩余个数的随机数，如此循环，直到达到指定大小
        if (setSize < mum) {
            generateCabinetPasswordList(length, mum, set);// 递归  fix  bug
        }

      }
}
