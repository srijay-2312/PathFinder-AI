package com.pathfinder.service;

import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;

@Component
public class SkillQuestionBank {
    public record QuestionSpec(String prompt, List<String> options, int correctIndex) {}

    public List<QuestionSpec> questions(String skill) {
        String key=skill==null?"":skill.toLowerCase(Locale.ROOT);
        if(key.contains("html")) return set(
                q("Which element represents the main content of a document?","<main>","<div>","<span>","<meta>",0),
                q("Which attribute gives an image a text alternative?","title","alt","src","role",1),
                q("Which element is appropriate for site navigation?","<nav>","<section>","<aside>","<strong>",0),
                q("Why use semantic HTML?","It removes CSS","It improves structure and accessibility","It encrypts data","It replaces JavaScript",1));
        if(key.contains("css")) return set(
                q("Which layout system is designed for two-dimensional rows and columns?","Flexbox","Grid","Float","Position",1),
                q("Which unit is relative to the root font size?","px","rem","vh","%",1),
                q("What does box-sizing: border-box include in the declared width?","Only content","Content, padding and border","Only margin","Only border",1),
                q("Which media query targets viewports up to 720px?","@media(min-width:720px)","@media(max-width:720px)","@supports(720px)","@screen(720px)",1));
        if(key.contains("javascript")) return set(
                q("Which keyword declares a block-scoped variable that can be reassigned?","var","let","const","static",1),
                q("What does Array.map return?","The original array only","A new transformed array","A Boolean","One array item",1),
                q("Which API attaches an event handler to an element?","addEventListener","querySelectorAll","createElement","setAttribute",0),
                q("What does await do inside an async function?","Blocks the whole browser","Waits for a promise result","Creates a loop","Cancels a request",1));
        if(key.contains("react")) return set(
                q("Which hook stores component state?","useMemo","useState","useEffect","useContext",1),
                q("Why are keys required when rendering lists?","To style items","To help React identify changed items","To call APIs","To encrypt props",1),
                q("What should update when a dependency used by an effect changes?","The browser URL","The effect should rerun","All components unmount","The build restarts",1),
                q("Which direction does data normally flow through props?","Child to parent only","Parent to child","Database to CSS","Randomly",1));
        if(key.contains("spring")) return set(
                q("Which annotation marks a REST controller?","@Entity","@RestController","@Repository","@Bean",1),
                q("What is dependency injection used for?","Creating SQL tables","Supplying object dependencies","Styling HTML","Compressing JSON",1),
                q("Which annotation maps an HTTP GET endpoint?","@GetMapping","@PostConstruct","@Column","@Service",0),
                q("What does Spring Data JPA primarily simplify?","CSS rendering","Database persistence","Image editing","DNS configuration",1));
        if(key.contains("java")) return set(
                q("Which principle hides internal state behind methods?","Inheritance","Encapsulation","Compilation","Overloading",1),
                q("Which collection stores unique values?","List","Set","ArrayList","Queue",1),
                q("Which keyword handles an exception after try?","throw","catch","final","case",1),
                q("What does an interface primarily define?","A database row","A contract of behavior","A package name","A memory address",1));
        if(key.contains("sql") || key.contains("mysql") || key.contains("database")) return set(
                q("Which clause filters rows before grouping?","ORDER BY","WHERE","HAVING","JOIN",1),
                q("Which operation combines related rows from tables?","JOIN","DROP","ALTER","TRUNCATE",0),
                q("Which function counts rows?","SUM","COUNT","AVG","MAX",1),
                q("What does a primary key guarantee?","Every value is duplicated","Each row has a unique identifier","All columns are text","The table has no indexes",1));
        if(key.contains("excel")) return set(
                q("Which symbol starts an Excel formula?","#","=","@","$",1),
                q("Which function calculates an arithmetic mean?","COUNT","AVERAGE","IF","LOOKUP",1),
                q("What is a PivotTable mainly used for?","Drawing images","Summarizing and analysing data","Writing Java code","Encrypting cells",1),
                q("Which reference remains fixed when copied?","A1","$A$1","A:A","1:1",1));
        if(key.contains("python")) return set(
                q("Which data type stores key-value pairs?","list","dict","tuple","set",1),
                q("Which keyword defines a function?","func","def","lambdaonly","method",1),
                q("What does a list comprehension create?","A database","A list from an iterable expression","A class only","A network socket",1),
                q("Which block handles exceptions?","if/else","try/except","for/while","with/as",1));
        if(key.contains("statistics")) return set(
                q("Which measure is the middle value of ordered data?","Mean","Median","Variance","Range",1),
                q("What does standard deviation describe?","Sample name","Data spread","Column count","File size",1),
                q("Correlation proves causation.","Always true","False","Only for small data","Only in Excel",1),
                q("Which chart is useful for viewing a distribution?","Histogram","Network diagram","Flowchart","Gantt chart",0));
        if(key.contains("machine learning") || key.contains("deep learning")) return set(
                q("Which dataset is used to estimate performance on unseen data?","Training set only","Test set","Source code","Feature name",1),
                q("What is overfitting?","Poor training and testing performance","Learning training noise and generalising poorly","Reducing features","Normalising values",1),
                q("A target label is required for which approach?","Supervised learning","Unsupervised learning only","Clustering only","Data cleaning",0),
                q("What does a loss function measure?","Storage size","Prediction error","Network speed","Row order",1));
        if(key.contains("network")) return set(
                q("Which protocol translates domain names to IP addresses?","HTTP","DNS","SSH","FTP",1),
                q("Which layer is responsible for IP routing?","Application","Network","Presentation","Session",1),
                q("What does a router connect?","Only files","Different networks","Only keyboards","Database columns",1),
                q("Which protocol provides reliable ordered transport?","UDP","TCP","ARP","ICMP",1));
        if(key.contains("linux")) return set(
                q("Which command lists directory contents?","ls","cd","pwd","mkdir",0),
                q("Which permission allows executing a file?","r","w","x","d",2),
                q("Which command shows the current directory?","cat","pwd","grep","touch",1),
                q("What does sudo provide?","Temporary elevated privileges","A text editor","A browser","A database",0));
        if(key.contains("security") || key.contains("authentication") || key.contains("siem")) return set(
                q("What should be stored instead of plaintext passwords?","Encrypted usernames","Salted password hashes","Browser history","API responses",1),
                q("Which principle grants only required permissions?","Open access","Least privilege","Security by obscurity","Default allow",1),
                q("What does multi-factor authentication require?","Two passwords","Evidence from multiple factor categories","One username","A public API",1),
                q("Which attack injects malicious database queries?","SQL injection","DDoS only","Phishing only","Port scanning",0));
        return set(
                q("Which action best demonstrates understanding of "+skill+"?","Explain and apply it in a new example","Bookmark a tutorial","Skip the practice","Copy a final solution",0),
                q("What should happen after an incorrect result?","Ignore it","Review the cause and retry","Unlock the next topic","Delete progress",1),
                q("Which evidence is strongest?","A working result with explained decisions","Time spent only","A copied answer","Opening every link",0),
                q("When is the skill ready to progress?","After measurable mastery","Immediately","After reading the title","Before practice",0));
    }

    private List<QuestionSpec> set(QuestionSpec... questions){return List.of(questions);}
    private QuestionSpec q(String prompt,String a,String b,String c,String d,int correct){return new QuestionSpec(prompt,List.of(a,b,c,d),correct);}
}
