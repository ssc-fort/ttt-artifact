# POV Categories

POV Outputs are classified into certain categories. 
Those categories are hierarchical. 

1. **stackoverflow** - a stackoverflow error is recorded
2. **stackoverflow/shallow** at stackoverflow error occurs at a depths of <=20
3. **stackoverflow/medium** at stackoverflow error occurs at a depths of >20 and <1000
4. **stackoverflow/deep** at stackoverflow error occurs at a depths of >1000
5. **out-of-memory** an out-of-memory error occurs
6. **domain-error** some other error or exception occurs, usually raised by the library. The error can be defined by the library, or a specific stdlib type used to signal precondition violations (like a Java's IllegalArgumentException or other runtime exceptions) can be used
7. **other-error** some other error not caught by any of the above categories occurs
8. **other-error/build** a build error occurs during building the POV project
9. **other-error/linkage** a linkage error occurs, e.g. the JVM not finding a certain class or method
10. **other-error/other** some other error not covered by any of the above categories occurs
11. **time-blowout** the timeout is reached, and recorded consumption times raise at least quadratically
12. **timeout** a timeout is reached, and none of the other categories applies

**Top-level categories** means that sub-categories are aggregated. 
E.g. **stackoverflow** is the top-category of **stackoverflow/shallow**, **stackoverflow/medium** and **stackoverflow/deep** . 

To use **specific categories** means to prefer (assign) categories like **stackoverflow/shallow** over their parent categories like **stackoverflow**. 



