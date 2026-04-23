import java.io.Serializable;

public class Question implements Serializable{
    private static final long serialVersionUID = 1L;

    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private char correct_answer;
    private String category;
    private String difficulty_level;

    public Question(String question , String optionA, String optionB, String optionC, String optionD,char correct_answer, String category, String diffuclty_level){
        this.question = question;
        this.optionA = optionA;
        this.optionB= optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correct_answer = correct_answer;
        this.category = category;
        this.difficulty_level = diffuclty_level;
    }

    public String getQuestion(){
        return question;
    }

    public String getOptionA(){
        return optionA;
    }

    public String getOptionB(){
        return optionB;
    }
    public String getOptionC(){
        return optionC;
    }
    public String getOptionD(){
        return optionD;
    }
    public char getCorrectAnswer(){
        return correct_answer;
    }
    public String getCategory(){
        return category;
    }
    public String getDifficultyLevel(){
        return difficulty_level;
    }

    public void displayQuestion(int number){
        System.out.println("Q" + number + ". " + question );
        System.out.println("A. " + optionA );
        System.out.println("B. " + optionB );
        System.out.println("C. " + optionC );   
        System.out.println("D. " + optionD );
        System.out.println("Category: " + category + " | Difficulty: " + difficulty_level);

    }

    @Override
    public String toString(){
        return  "Question{" +
                "questionText='" + question + '\'' +
                ", correctAnswer=" + correct_answer +
                ", category='" + category + '\'' +
                ", difficulty='" + difficulty_level + '\'' +
                '}';
    }
}