By Qizhe (Charles) Yang

# Weather API

## Introduction

This is the API for the Weather API using 
the external API from 
[Open Weather](https://openweathermap.org) 
with key from Charles Yang.

## How to use

```
import weatherAPI.*;
```
The current location of this package is ```
~/CSCI201-Final-Project/WeatherAPI``` 
and if you are using IntelliJ just mark 
```~/WeatherAPI/src``` as module.

To use it in eclipse, find ```weatherapi.jar``` 
in the ```WeatherAPI``` folder and add it to class
path just like how you add gson to path. Also, due to
the use of gson, also add the ```gson-2.9.1.jar``` to
path, other gson version are not tested but should also
work.

A simple use case is provided in TestAPI folder as
```WeatherTest.java``` and please refer to that.