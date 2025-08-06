package com.medwand.clientapp.model;

/**
 * Created by Yadrian Serrano Garcia on 5/8/20
 * Copyright (c) 2020 MedWand Solutions, Inc
 */
public class WelcomePage {

    private int position;
    private int image;
    private int title;
    private int description;

    public WelcomePage(int position, int image, int title, int description) {
        this.position = position;
        this.image = image;
        this.title = title;
        this.description = description;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public int getImage() {
        return image;
    }

    public void setImage(int image) {
        this.image = image;
    }

    public int getTitle() {
        return title;
    }

    public void setTitle(int title) {
        this.title = title;
    }

    public int getDescription() {
        return description;
    }

    public void setDescription(int description) {
        this.description = description;
    }
}
