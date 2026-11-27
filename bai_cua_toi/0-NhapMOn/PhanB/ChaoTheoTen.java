package PhanB;

public class ChaoTheoTen {
    public static void main(String[] args){ 
        if(args.length == 0){
            System.out.print("Vui lòng nhập tên của bạn ví dụ: java ChaoTheoTen.java Đức");
        }
        String name = args[0];
        System.out.printf("Xin Chào %s",name);
    }
}
