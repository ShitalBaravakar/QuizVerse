package com.myquiz.app;

import java.util.ArrayList;
import java.util.List;

public class AptQuestions {
    private static Question n(String t, String c, String a, String b, String d, String e) {
        return Q.make("Aptitude", t, c, a, b, d, e);
    }

    public static List<Question> all() {
        List<Question> l = new ArrayList<>();
        l.add(n("What comes next in the series 2, 4, 8, 16, ?", "32", "24", "30", "28", "Each term is double the previous one."));
        l.add(n("What comes next in the series 3, 6, 9, 12, ?", "15", "14", "16", "18", "The series adds 3 each time."));
        l.add(n("What comes next in the series 1, 4, 9, 16, ?", "25", "20", "24", "36", "These are squares of 1, 2, 3, 4, 5."));
        l.add(n("What comes next in the series 5, 10, 20, 40, ?", "80", "60", "70", "100", "Each term is double the previous one."));
        l.add(n("What comes next in the series 2, 3, 5, 7, 11, ?", "13", "12", "14", "15", "These are prime numbers."));
        l.add(n("What comes next in the series A, C, E, G, ?", "I", "H", "J", "K", "Every second letter."));
        l.add(n("Find the odd one out: Apple, Mango, Potato, Banana", "Potato", "Apple", "Mango", "Banana", "Potato is a vegetable, the others are fruits."));
        l.add(n("Find the odd one out: Dog, Cat, Cow, Eagle", "Eagle", "Dog", "Cat", "Cow", "Eagle is a bird, the others are mammals."));
        l.add(n("A man faces North and turns right. Which direction does he face now?", "East", "West", "South", "North", "Right of North is East."));
        l.add(n("A man walks 5 km north and then 5 km south. How far is he from the start?", "0 km", "5 km", "10 km", "2.5 km", "He returns to the starting point."));
        l.add(n("What is the angle between the clock hands at 3:00?", "90 degrees", "60 degrees", "120 degrees", "180 degrees", "The hands are three hours apart: 3 x 30 degrees."));
        l.add(n("What is the angle between the clock hands at 6:00?", "180 degrees", "90 degrees", "120 degrees", "360 degrees", "They point in opposite directions."));
        l.add(n("If CAT is coded as DBU, how is DOG coded?", "EPH", "ENH", "EOH", "FPI", "Each letter is shifted forward by 1."));
        l.add(n("If A = 1, B = 2, C = 3 and so on, what is the value of Z?", "26", "25", "24", "27", "Z is the 26th letter."));
        l.add(n("How many minutes are there in 2.5 hours?", "150", "120", "140", "160", "2.5 x 60 = 150."));
        l.add(n("What is 10% of 250?", "25", "19", "35", "31", "10% of 250 = 250 x 10 / 100."));
        l.add(n("What is 20% of 150?", "30", "45", "27", "39", "20% of 150 = 150 x 20 / 100."));
        l.add(n("What is 25% of 240?", "60", "78", "72", "66", "25% of 240 = 240 x 25 / 100."));
        l.add(n("What is 15% of 200?", "30", "15", "21", "27", "15% of 200 = 200 x 15 / 100."));
        l.add(n("What is 40% of 350?", "140", "280", "182", "168", "40% of 350 = 350 x 40 / 100."));
        l.add(n("A price rises from Rs 200 to Rs 250. What is the percentage increase?", "25%", "21%", "29%", "31%", "Increase = (250 - 200) / 200 x 100 = 25%."));
        l.add(n("A price rises from Rs 400 to Rs 500. What is the percentage increase?", "25%", "31%", "45%", "19%", "Increase = (500 - 400) / 400 x 100 = 25%."));
        l.add(n("A price rises from Rs 50 to Rs 60. What is the percentage increase?", "20%", "40%", "14%", "22%", "Increase = (60 - 50) / 50 x 100 = 20%."));
        l.add(n("Rs 240 is divided in the ratio 3:5. What is the larger share?", "Rs 150", "Rs 105", "Rs 300", "Rs 120", "Larger share = 240 x 5 / 8 = 150."));
        l.add(n("Rs 150 is divided in the ratio 2:3. What is the larger share?", "Rs 90", "Rs 99", "Rs 72", "Rs 81", "Larger share = 150 x 3 / 5 = 90."));
        l.add(n("Rs 180 is divided in the ratio 4:5. What is the larger share?", "Rs 100", "Rs 200", "Rs 90", "Rs 120", "Larger share = 180 x 5 / 9 = 100."));
        l.add(n("A car covers 180 km in 3 hours. What is its average speed?", "60 km/h", "66 km/h", "48 km/h", "78 km/h", "Speed = 180 / 3 = 60 km/h."));
        l.add(n("A car covers 300 km in 5 hours. What is its average speed?", "60 km/h", "66 km/h", "54 km/h", "90 km/h", "Speed = 300 / 5 = 60 km/h."));
        l.add(n("A car covers 240 km in 4 hours. What is its average speed?", "60 km/h", "42 km/h", "78 km/h", "66 km/h", "Speed = 240 / 4 = 60 km/h."));
        l.add(n("A train runs at 60 km/h for 5 hours. What distance does it cover?", "300 km", "600 km", "210 km", "240 km", "Distance = speed x time = 60 x 5."));
        l.add(n("A train runs at 45 km/h for 4 hours. What distance does it cover?", "180 km", "144 km", "216 km", "270 km", "Distance = speed x time = 45 x 4."));
        l.add(n("What is the average of 10, 20, 30, 40, 50?", "30", "21", "27", "39", "Sum 150 divided by 5 numbers = 30."));
        l.add(n("What is the average of 12, 18, 24?", "18", "36", "23", "19", "Sum 54 divided by 3 numbers = 18."));
        l.add(n("What is the average of 5, 15, 25, 35?", "20", "18", "24", "16", "Sum 80 divided by 4 numbers = 20."));
        l.add(n("What is the simple interest on Rs 1000 at 10% per annum for 2 year(s)?", "Rs 200", "Rs 260", "Rs 180", "Rs 140", "SI = P x R x T / 100 = 200."));
        l.add(n("What is the simple interest on Rs 2000 at 5% per annum for 3 year(s)?", "Rs 300", "Rs 330", "Rs 210", "Rs 600", "SI = P x R x T / 100 = 300."));
        l.add(n("What is the simple interest on Rs 5000 at 8% per annum for 1 year(s)?", "Rs 400", "Rs 440", "Rs 800", "Rs 480", "SI = P x R x T / 100 = 400."));
        l.add(n("An article bought for Rs 200 is sold for Rs 250. What is the profit percent?", "25%", "15%", "23%", "21%", "Profit = 50, so profit% = 50/200 x 100 = 25%."));
        l.add(n("An article bought for Rs 500 is sold for Rs 600. What is the profit percent?", "20%", "30%", "26%", "40%", "Profit = 100, so profit% = 100/500 x 100 = 20%."));
        l.add(n("An article bought for Rs 80 is sold for Rs 100. What is the profit percent?", "25%", "45%", "27%", "21%", "Profit = 20, so profit% = 20/80 x 100 = 25%."));
        l.add(n("A can finish a job in 12 days and B in 6 days. Working together, in how many days will they finish it?", "4 days", "14 days", "7 days", "5 days", "Combined rate = 1/12 + 1/6 = 1/4 per day."));
        l.add(n("A can finish a job in 10 days and B in 15 days. Working together, in how many days will they finish it?", "6 days", "9 days", "8 days", "1 days", "Combined rate = 1/10 + 1/15 = 1/6 per day."));
        l.add(n("A can finish a job in 20 days and B in 30 days. Working together, in how many days will they finish it?", "12 days", "15 days", "13 days", "24 days", "Combined rate = 1/20 + 1/30 = 1/12 per day."));
        l.add(n("A father is 3 times as old as his son. The sum of their ages is 48 years. What is the son's age?", "12 years", "7 years", "2 years", "15 years", "Son = x, father = 3x, so 4x = 48 and x = 12."));
        l.add(n("A father is 3 times as old as his son. The sum of their ages is 40 years. What is the son's age?", "10 years", "13 years", "8 years", "11 years", "Son = x, father = 3x, so 4x = 40 and x = 10."));
        l.add(n("An item marked at Rs 1000 is sold at 10% discount. What is the selling price?", "Rs 900", "Rs 810", "Rs 1800", "Rs 1080", "Selling price = 1000 - 10% of 1000 = 900."));
        l.add(n("An item marked at Rs 800 is sold at 25% discount. What is the selling price?", "Rs 600", "Rs 900", "Rs 1200", "Rs 660", "Selling price = 800 - 25% of 800 = 600."));
        l.add(n("An item marked at Rs 500 is sold at 20% discount. What is the selling price?", "Rs 400", "Rs 200", "Rs 520", "Rs 320", "Selling price = 500 - 20% of 500 = 400."));
        return l;
    }
}
