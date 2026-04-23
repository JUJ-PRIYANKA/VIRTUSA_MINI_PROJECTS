public class Result{
    private String userName;
    private int totalQuestions;
    private int attempted;
    private int correct_ans;
    private int wrong_ans;
    private int not_attempted;
    private double percentage;
    private String Remarks;

    public Result(String userName , int totalQuestions, int attempted, int correct_ans, int wrong_ans, int not_attempted){
        this.userName = userName;
        this.totalQuestions = totalQuestions;
        this.attempted = attempted;
        this.correct_ans = correct_ans;
        this.wrong_ans = wrong_ans;
        this.not_attempted = not_attempted;
        this.percentage = totalQuestions == 0?0: ((double)correct_ans / totalQuestions) * 100;
        this.Remarks = generateRemark();
    }

    private String generateRemark(){
        if (percentage >=90) return "Outstanding performance!";
        if(percentage>=75) return "Great job!";
        if(percentage>=50) return "Good effort, but there's room for improvement.";
        if (percentage>=25) return "Needs improvement, keep practicing!";
        return "Better luck next time, keep learning!"; 

    }
    public void displayResult(){
        System.out.println("Quiz Result for: " + userName);
        System.out.println("Total Questions: " + totalQuestions);
        System.out.println("Attempted: " + attempted);
        System.out.println("Correct Answers: " + correct_ans);
        System.out.println("Wrong Answers: " + wrong_ans);
        System.out.println("Not Attempted: " + not_attempted);
        System.out.printf("Percentage: %.2f%%\n", percentage);
        System.out.println("Remarks: " + generateRemark());

        System.out.println("--------------------------------------------------");
        System.out.println("Performance analysis");
        if (percentage >=90){
            System.out.println("Excellent subject knowledge and understanding.");
            System.out.println("Consistent performance across all question categories.");
        }
        else if(percentage>=75){
            System.out.println("Good grasp of the subject matter.");
            System.out.println("Some minor areas for improvement.");
        }
        else if(percentage>=50){
            System.out.println("Basic understanding of the subject.");
            System.out.println("Several areas for improvement identified.");
        }
        else if (percentage>=25){
            System.out.println("Limited understanding of the subject.");
            System.out.println("Significant areas for improvement needed.");
        }
        else{
            System.out.println("Poor understanding of the subject.");
            System.out.println("Extensive improvement required across all areas.");
        }
    }
    
}
