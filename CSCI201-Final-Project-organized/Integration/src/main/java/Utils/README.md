By Jin Yang

# Database

## Introduction

This directory contains the utility files, including database setup.

## Database 
Location: ```/src/database```

**TestDBConnection.java**: Currently only tests CRUD functions of TravelPlan table.

**create_tables.sql**: creates the MySQL database

**insert_test_data.sql**: inserts 2 rows of test data for all the tables.

### How to use

```
import database.TestDBConnection;
```
**IntelliJ**: Mark
```~/Utils/src``` as module.

**Eclipse**: Right click ```~/Utils/src``` folder and select ```Build Path``` -> ```Use as Source folder```