package com.psy.base;

import lombok.Data;

@Data
public class StepTime {

    public StepTime(Integer step, String userName,String time) {
        this.step = step;
        this.userName = userName;
        this.time = time;
    }

    Integer step;
    String userName;
    String time;
}
