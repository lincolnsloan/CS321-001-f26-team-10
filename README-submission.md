### Team 10
The team is done with the project.
## Team Members

| Last Name | First Name | GitHub User Name |
|-----------|------------|------------------|
| Dombrowsky| Gavin      | gavindombrowsky  |
| Sloan     | Lincoln    | lincolnsloan     |
| Rangel    | Michael    | MichaelR25       |

# Test Results
How many of the dumpfiles matched (using the check-dump-files.sh script)?
9 of 9 dump files matched.
```
./check-dump-files.sh 

Checking your dump files against sample dump files...


Test type accepted-ip:  PASSED!

Test type accepted-time:  PASSED!

Test type invalid-ip:  PASSED!

Test type invalid-time:  PASSED!

Test type failed-ip:  PASSED!

Test type failed-time:  PASSED!

Test type reverseaddress-ip:  PASSED!

Test type reverseaddress-time:  PASSED!

Test type user-ip:  PASSED!
```

How many of the btree query files results matched (using the check-btree-search.sh script)?
18 of 18 BTree query results matched (9 query-file tests and 9 top-25 frequency tests).
```
./check-btree-search.sh 

Test QUERY-accepted-ip.txt:   PASSED!

Test QUERY-accepted-time.txt:   PASSED!

Test QUERY-invalid-ip.txt:   PASSED!

Test QUERY-invalid-time.txt:   PASSED!

Test QUERY-failed-ip.txt:   PASSED!

Test QUERY-failed-time.txt:   PASSED!

Test QUERY-reverseaddress-ip.txt:   PASSED!

Test QUERY-reverseaddress-time.txt:   PASSED!

Test QUERY-user-ip.txt:   PASSED!


Test top 25 frequencies on QUERY-accepted-ip.txt:  PASSED!

Test top 25 frequencies on QUERY-accepted-time.txt:  PASSED!

Test top 25 frequencies on QUERY-invalid-ip.txt:  PASSED!

Test top 25 frequencies on QUERY-invalid-time.txt:  PASSED!

Test top 25 frequencies on QUERY-failed-ip.txt:  PASSED!

Test top 25 frequencies on QUERY-failed-time.txt:  PASSED!

Test top 25 frequencies on QUERY-reverseaddress-ip.txt:  PASSED!

Test top 25 frequencies on QUERY-reverseaddress-time.txt:  PASSED!

Test top 25 frequencies on QUERY-user-ip.txt:  PASSED!
```
How many of the database query files results matched (using the check-db-search.sh script)?
9 of 9 database query files matched.
```
./check-db-search.sh 

Test DB-QUERY-accepted-ip.txt:  PASSED!

Test DB-QUERY-accepted-time.txt:  PASSED!

Test DB-QUERY-invalid-ip.txt:  PASSED!

Test DB-QUERY-invalid-time.txt:  PASSED!

Test DB-QUERY-failed-ip.txt:  PASSED!

Test DB-QUERY-failed-time.txt:  PASSED!

Test DB-QUERY-reverseaddress-ip.txt:  PASSED!

Test DB-QUERY-reverseaddress-time.txt:  PASSED!

Test DB-QUERY-user-ip.txt:  PASSED!
```

# AWS Notes
Brief reflection on your experience with running your code on AWS.
Running the instance of AWS of the project went well, I was able to clone the code to the instance and run the commands.
Some of the issues I encountered was the cache was not passing the tests because I did not correctly implement the cache to Btree and SSHCreateBTree.
After copying my Cache.java, KeyInterface.java, and CacheInterface.java and doing the needed changing for Btree and SSHCreateBTree and reruning the commands
from the README, it passed all the 9 dump file tests.

![AWS console showing the running EC2 instance](images/image.png)
![AWS console running the command](images/image-1.png)
![AWS console running the command2](images/image-2.png)
![AWS console running the command3](images/image-3.png)
![AWS console running the command4](images/image-4.png)
![AWS console running the command4](images/image-5.png)
![AWS console running the command5](images/image-6.png)

# Reflection

The first subsection below should include how the team used AI tools to help with the
project,including which tools were used, how they were used, and any benefits or challenges
encountered.

Provide a reflection by each of the team member (in a separate subsection for each team member) on
their experience with the project, including what they learned, what they found challenging, and how
they overcame those challenges.

## AI Usage
Gavin:
I used Claude for any troubleshooting issues and errors in the code to help me understand error codes to fix the issues in my code. 

Lincoln:
For this project I used Cursor Grok, which I used to troubleshoot code that I wrote, and more frequently to write code itself for me to review and approve. I double checked everything it wrote and gave it very detailed prompts for each section I wanted it to write. Overall I found very few errors in what it wrote but it's most frequent mistakes were writing outside the scope of my prompt, deleting variables which would be used in future portions of the assignment, and wanting to add extra unnecessary files/tests. 

Micheal:
I used Gemini Neon/Pro for this project to aid with debugging and catching bugs early before they became an issue. I also used Gemini to help refresh my memory when it came to parsing command line arguments. It was especially useful when learning the SQLite library. I was able to quickly learn and use the library thanks to Gemini

## Reflection (Team member name: Gavin Dombrowsky)
    This project showed me how the data structure works and how it works on the disk. Creating the Btree showed me how to use the node records, the byte offsets as pointers, and how the root was held in memory. The Btree file helped me to understand how read and write holding the root in memory and not just objects in the RAM. In this project I helped create BTree, the constructors, making sure BTree passed all the needed tests, making the AWS instance and running the commands to run the project. 

    I also learned on how to use the test scripts and making sure that it passed the create-btree.sh and the check-dump-files.sh. I made sure to run this commands on the AWS instance and making sure all the tests past on a linux distribution. This project helped to work within a group setting and creating equal work, making sure to communicate in a group setting, and using a scrum to divide tasks between a group.  
    
## Reflection (Team member name: Lincoln Sloan)
    The hardest part of this project was understanding what exactly it did. The README was very long for my standards, but needed to be in order to sum up the purpose of the project. The project video was much more digestable and watching it first gave me a good base in order to get through the README. Creating a btree data structure in a more practical, rather than abstract context gave me a greater understanding of how they may be used in the real world. Overall I gained a greater depth of understanding of btrees from this project. 

    Doing this in a group setting using scrum was very useful for my learning. Going over other people's solutions to tasks often presented me with solutions that I wouldn't have thought of or decided to take. It showed me how wide of a variety of ways there is to accomplish any given issue. I used scrum in CS-208, but on a much smaller project. I think using it on a project of this size helped me gain a greater view of the advantages of the process. 

## Reflection (Team member name: Michael Rangel)
    This project was pretty difficult, however it was also pretty fun. This was my first time programming in a group setting, which turned out to be a very valuable experience. I learned the importance of communicating between teammates and the importance of setting goals/project boards. Additionally, through this project I learned how a btree data structure works in practice, unlike the typical assignment that simply tests functionallity. Seeing all the different subsystems come together to make a full program was extremely satisfying and was fun to work on.

# Additional Notes
N/A