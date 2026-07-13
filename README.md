This repository contains a webservice used to couple simulations with the bacasable

## How to run

```
docker pull  romainreuillon/bacasable
docker run -it -p 8080:8080 openmole/bacasable
```

Then you can go to `http://localhost:8080/docs` to get the swagger an check the API

## How to compile

```
sbt "project application" docker:publishLocal
```
