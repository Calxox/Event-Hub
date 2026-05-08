# EventHub

EventHub is a state-of-the-art web platform for university clubs and student organizations to create, publish, and manage
events. Students can browse upcoming events, RSVP, and get reminders. Club organizers can track attendance and gather
feedback

## Features

* **Home Page**
  - As an anonymous user you are prompted to signup before you are able to see events
  - As an logged in user you can see, upcoming events, events with tags (coming soon)

* **Authentication Pages**
  - These pages include authentication, password hashing to our database and password requirements, users can login, signup or logout depending on the context
 
* **Events Page**
  - This page includes the list of events, when clicked on it shows the RSVP feature which is reflected in their dashboard, it is also authenticated so only the normal user can apply
 
* **Dashboard**
  - This page includes everything the user has done on the platform, rsvped, created events and managing those thing
    

## Quick Start

**This is assuming you already have your daemon running**
```bash
# build
docker build -t eventhub . 

# run
docker run -p 8080:8080 -v "$(pwd)"/tmp:/app/tmp eventhub
```

This is the Admin role account (temporary):

- Username: ADMIN
- Password:ThisIsThePowerOfAdmin1!
