package main.java;

public class BidException extends Exception{
    public BidException(String message){
        super(message); //调用父类含参构造函数
    }
}
