package com.Polarice3.Goety.api.entities.ally;

public interface INotice {

    default void setNotice(String notice) {
    }

    default String getNotice() {
        return "";
    }
}
