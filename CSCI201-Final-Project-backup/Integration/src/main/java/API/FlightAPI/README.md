By Qizhe (Charles) Yang

# Flight API

## Introduction

This is the API for the Flight API using
the external API from
[Rapid API](rapidapi.com) which
collects information from [Booking](booking.com) and then
process the collected data to combine code share flights
into one single output and display connecting flights
with key from Charles Yang.

## How to use

```
import flightAPI.*;
```
The current location of this package is ```
~/CSCI201-Final-Project/FlightAPI```
and if you are using IntelliJ just mark
```~/FlightAPI/src``` as module.

To use it in eclipse, find ```flightapi.jar```
in the ```FlightAPI``` folder and add it to class
path just like how you add gson to path. Also, due to
the use of gson, also add the ```gson-2.9.1.jar``` to
path, other gson version are not tested but should also
work.

A simple use case is provided in TestAPI folder as
```FlightTest.java``` and please refer to that.