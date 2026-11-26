package edu.campuscare.ticket;
public final class PriorityEngine {
 private PriorityEngine(){}
 public record Result(int score,String priority){}
 public static Result calculate(int severity,int affected,int importance){if(severity<1||severity>5||affected<1||affected>100000||importance<1||importance>5)throw new IllegalArgumentException("Invalid priority inputs");int score=severity*12+(affected>=100?20:affected>=30?15:affected>=10?10:5)+importance*4;return new Result(score,score>=80?"P0":score>=60?"P1":score>=40?"P2":"P3");}
}
