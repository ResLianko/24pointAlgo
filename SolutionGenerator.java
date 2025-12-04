package com.example.generator;

import java.util.*;

import static com.example.judge.Judgeplayer.calculate;//导入求值器（calculate函数）



public class SolutionGenerator {
    private static final int TARGET = 24;
    private static final double EPSILON = 1e-3;

    public static void main(String[] args) {
        /* 对所有可解情形输出多个解（是不是能输出所有解我没作证明，但每个可解况至少输出一个解）
        List<List<Integer>> combinations = new ArrayList<>();//auto

        int k = 13;
        int start = 1;
        int size = 4;

        generateCombinations(combinations, new ArrayList<>(), start, k, size);
        //System.out.println(combinations.size());


        int cntCanSolve = 0;//有解的组合数量

        for (List<Integer> combination : combinations) {
            System.out.println("组合：" + combination);
            List<String> sols = new ArrayList<>();
            if (findSolutions(combination, sols)) {
                cntCanSolve++;
                System.out.println("解法：");
                for (String sol : sols) {
                    System.out.println(sol);
                }
            } else {
                System.out.println("无解");
            }
            System.out.println();
        }

        System.out.println("总组合数：" + combinations.size());//总组合数：1820（元素可重复，组合不可重复）
        System.out.println("有解组合数：" + cntCanSolve);//1362
        */

        List<Integer> tstLst = Arrays.asList(11, 12, 12, 12);
        List<String> sols = new ArrayList<>();



        if (findSolutions(tstLst, sols)) {
            for (String sol : sols) {
                System.out.println(sol);
            }
        } else {
            System.out.println("无解");
        }

        //...
    }



    //递归 & 回溯 :
    //若 k, start, size = 13, 1, 4 ，就生成共 1820 种组合（元素可重复，组合不可重复），包括可解的和不可解的
    //顺序是非严格递增，即不减
    public static void generateCombinations(List<List<Integer>> combinations, List<Integer> current, int start, int k, int size) {
        if (current.size() == size) {
            combinations.add(new ArrayList<>(current));
            return;
        }
        for (int i = start; i <= k; i++) {
            current.add(i);
            generateCombinations(combinations, current, i, k, size);
            current.remove(current.size() - 1);//删除末元素，恢复到递归之前的状态，从而尝试其他可能的组合
        }
    }



    //搜索可行解，修改解集（一个组合的所有解）列表，返回有解 / 无解的 bool 值
    //其中调用 generateExpressions() 方法
    public static boolean findSolutions(List<Integer> nums, List<String> sols) {
        List<String> exps = new ArrayList<>();//auto
        List<List<Integer>> allPers = new ArrayList<>();//一个组合的所有排列
        permute(nums, 0, allPers);

        for (List<Integer> per : allPers) {
            generateExpressions(per, exps);//把所有排列产生的表达式都逐步加入 exps 中
        }


        List<String> uniqueExps = new ArrayList<>(new HashSet<>(exps));//去重

        double val;
        for (String exp : uniqueExps) {
            try {
                val = calculate(exp);
            } catch (ArithmeticException e) {
                continue;
            }

            if (Math.abs(val - TARGET) < EPSILON) {
                sols.add(exp);
            }
        }

        return !sols.isEmpty();
    }



    //对一个确定的排列生成可能的答案表达式
    //注意到，括号的施加方式能且仅能化归为 (((a*b)*c)*d) 和 ((a*b)*(c*d)) 和 (a*(b*c)*d) 等 6 类
    public static void generateExpressions(List<Integer> nums, List<String> exps) {
        String[] operators = {"+", "-", "*", "/"};//字符串常量数组

        for (String op1 : operators) {
            for (String op2 : operators) {
                for (String op3 : operators) {
                    //形式1
                    String expression1 = "(((" + nums.get(0) + op1 + nums.get(1) + ")" + op2 + nums.get(2) + ")" + op3 + nums.get(3) + ")";
                    exps.add(expression1);

                    //形式2
                    String expression2 = "((" + nums.get(0) + op1 + nums.get(1) + ")" + op2 + "(" + nums.get(2) + op3 + nums.get(3) + "))";
                    exps.add(expression2);

                    //形式3
                    String expression3 = "(" + nums.get(0) + op1 + "(" + nums.get(1) + op2 + nums.get(2) + ")" + op3 + nums.get(3) + ")";
                    exps.add(expression3);

                    //形式4：((a*(b*c))*d)
                    String expression4 = "((" + nums.get(0) + op1 + "(" + nums.get(1) + op2 + nums.get(2) + "))" + op3 + nums.get(3) + ")";
                    exps.add(expression4);

                    //形式5：(a*((b*c)*d))
                    String expression5 = "(" + nums.get(0) + op1 + "((" + nums.get(1) + op2 + nums.get(2) + ")" + op3 + nums.get(3) + "))";
                    exps.add(expression5);

                    //形式6：(a*(b*(c*d)))
                    String expression6 = "(" + nums.get(0) + op1 + "(" + nums.get(1) + op2 + "(" + nums.get(2) + op3 + nums.get(3) + ")))";
                    exps.add(expression6);

                    //注：除零错的判断太繁琐了，考虑交给调用求值器的函数处理，参见 findSolutions() 方法中的 try-catch
                }
            }
        }
    }



    //递归回溯，生成所有排列
    private static void permute(List<Integer> nums, int start, List<List<Integer>> result) {
        //调用时，请将 start 参数置为 0
        if (start == nums.size() - 1) {
            result.add(new ArrayList<>(nums));
            return;
        }
        for (int i = start; i < nums.size(); i++) {
            java.util.Collections.swap(nums, start, i);
            permute(nums, start + 1, result);
            java.util.Collections.swap(nums, start, i);//回溯
        }
    }



}