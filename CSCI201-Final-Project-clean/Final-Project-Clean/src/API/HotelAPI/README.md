By Qizhe (Charles) Yang

# Hotel API

## Introduction

This is the API for the Hotel API using
the external API from
[Rapid API](rapidapi.com) and [API DOJO](apidojo.net) which
collects information from Hotels of Expedia(hotels.com)
and then passing location information to [OpenCage](opencagedata.com)
to return the actual address of hotels of the city searched
with key from Charles Yang.

## How to use

```
import hotelAPI.*;
```
The current location of this package is ```
~/CSCI201-Final-Project/HotelAPI```
and if you are using IntelliJ just mark
```~/HotelAPI/src``` as module.

To use it in eclipse, find ```hotelapi.jar```
in the ```HotelAPI``` folder and add it to class
path just like how you add gson to path. Also, due to
the use of gson, also add the ```gson-2.9.1.jar``` to
path, other gson version are not tested but should also
work.

A simple use case is provided in TestAPI folder as
```HotelTest.java``` and please refer to that.