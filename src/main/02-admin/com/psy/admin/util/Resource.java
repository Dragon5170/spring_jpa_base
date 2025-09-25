//package com.psy.admin.util;
//
//public class Resource{
//    public void p(String a){
//        System.out.println("xxx="+a);
//    }
//
//    public static class Instance{
//         static Resource resource = new Resource();
//    }
//
//    public static Resource getInstance(){
////        return SomeThing.INSTANCE.getInstance();
//        return Instance.resource;
//    }
//
//    public enum SomeThing {
//        INSTANCE;
//         Resource instance;
//        SomeThing() {
//            instance = new Resource();
//        }
//        public Resource getInstance() {
//            return instance;
//        }
//    }
//
//    public static void main(String[] args){
//        for(int i=0;i<1000;i++)
//        getInstance().p("哈哈哈");
//    }
//}
