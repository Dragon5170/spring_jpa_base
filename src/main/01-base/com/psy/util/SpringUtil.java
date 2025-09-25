package com.psy.util;

import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

@Component
public class SpringUtil implements ApplicationContextAware {

      
     /**
        * 当前IOC
        *
        */
       private static ApplicationContext applicationContext;
        /**
         * 设置applicationContext
         */
       @Override
       public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
          this.applicationContext = applicationContext;
       }
    
       /**
        * 从当前IOC获取bean
        * @return
        */
       public static Object getObject(String beanName){
           return applicationContext.getBean(beanName);
       }
    
       public static void showClass(){
          String[] beanDefinitionNames = applicationContext.getBeanDefinitionNames();
          for(String beanDefinitionName : beanDefinitionNames){
             System.out.println(beanDefinitionName);
          }
       }

    public static void main(String[] args) {
        Double  a=-129d;
        Double  b=-129d;
        System.out.println(a == b);
        System.out.println(a.intValue() == b.intValue());
        System.out.println(a.equals(b));
    }

    }