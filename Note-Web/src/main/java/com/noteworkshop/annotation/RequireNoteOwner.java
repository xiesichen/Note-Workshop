package com.noteworkshop.annotation;


import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireNoteOwner {

    String message() default "您没有权限操作该笔记";

    String idParam() default "id";
}
