package com.bankcore.controller;

import com.bankcore.app.AppContext;

public abstract class BaseController implements AppContextAware {

    protected AppContext app;

    @Override
    public void setAppContext(AppContext context) {
        this.app = context;
    }
}
