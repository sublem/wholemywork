package basics;

import java.util.ArrayList;
import java.util.List;

public class Main {
    static void main(String[] args) {
        Point p1 = new Point(0,0);
        Point p2 = new Point(3,4);
        System.out.println(p1);

        Segment line = new Segment(p1,p2);
        System.out.println("Length of line= " + line.length());

        List<Point> myPoints = new ArrayList<>();

        myPoints.add(p1);
        myPoints.add(p2);
        myPoints.add(new Point(5,0));

        Polygon poly = new Polygon(myPoints);


    }
}