package com.allst.dm.command;

public abstract class Command {
    public abstract void perform();
    public abstract void undo();
}
