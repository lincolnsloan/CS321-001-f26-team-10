### Team Name 
## Team Members

| Last Name | First Name | GitHub User Name |
|-----------|------------|------------------|
| Dombrowsky| Gavin      | gavindombrowsky  |
| Sloan     | Lincoln    | lincolnsloan     |
| Rangel       | Michael        | MichaelR25              |

# Test Results
How many of the dumpfiles matched (using the check-dump-files.sh script)?

How many of the btree query files results matched (using the check-btree-search.sh script)?

How many of the database query files results matched (using the check-db-search.sh script)?


# AWS Notes
Brief reflection on your experience with running your code on AWS.
Running the instance of AWS of the project went well, I was able to clone the code to the instance and run the commands.
Some of the issues I encountered was the cache was not passing the tests because I did not correctly implement the cache to Btree and SSHCreateBTree.
After copying my Cache.java, KeyInterface.java, and CacheInterface.java and doing the needed changing for Btree and SSHCreateBTree and reruning the commands
from the README, it passed all the 9 dump file tests.

![AWS console showing the running EC2 instance](image.png)
![AWS console running the command](image-1.png)
![AWS console running the command2](image-2.png)
![AWS console running the command3](image-3.png)
![AWS console running the command4](image-4.png)
![AWS console running the command4](image-5.png)
![AWS console running the command5](image-6.png)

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
## Reflection (Team member name: )

# Additional Notes
TBD

