### Team Name 
## Team Members

| Last Name | First Name | GitHub User Name |
|-----------|------------|------------------|
| Dombrowsky| Gavin      | gavindombrowsky  |
| Sloan     | Lincoln    | lincolnsloan     |
| Rangel    | Michael    | MichaelR25       |

# Test Results
How many of the dumpfiles matched (using the check-dump-files.sh script)?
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
## Reflection (Team member name: Gavin Dombrowsky)
    This project showed me how the data structure works and how it works on the disk. Creating the Btree showed me how to use the node records, the byte offsets as pointers, and how the root was held in memory. The Btree file helped me to understand how read and write holding the root in memory and not just objects in the RAM. In this project I helped create BTree, the constructors, making sure BTree passed all the needed tests, making the AWS instance and running the commands to run the project. 

    I also learned on how to use the test scripts and making sure that it passed the create-btree.sh and the check-dump-files.sh. I made sure to run this commands on the AWS instance and making sure all the tests past on a linux distribution. This project helped to work within a group setting and creating equal work, making sure to communicate in a group setting, and using a scrum to divide tasks between a group. 

    I used Claude for any troubleshooting issues and errors in the code to help me understand error codes to fix the issues in my code. 
    
## Reflection (Team member name: )
## Reflection (Team member name: Michael Rangel)
    This project was pretty difficult, however it was also pretty fun. This was my first time programming in a group setting, which turned out to be a very valuable experience. I learned the importance of communicating between teammates and the importance of setting goals/project boards. Additionally, through this project I learned how a btree data structure works in practice, unlike the typical assignment that simply tests functionallity. Seeing all the different subsystems come together to make a full program was extremely satisfying and was fun to work on.

    I used Gemini Neon/Pro for this project to aid with debugging and catching bugs early before they became an issue. I also used Gemini to help refresh my memory when it came to parsing command line arguments. It was especially useful when learning the SQLite library. I was able to quickly learn and use the library thanks to Gemini

# Additional Notes
TBD

