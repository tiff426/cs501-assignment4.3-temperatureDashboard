## Assignment 4.3
This application is a temperature dashboard that simulates real-time temperature updates. The application also has a chart and summary stats (average, min, max) that update in real time. For the readings, data is sumulated every 2 seconds using coroutines, and StateFlow is used for reactice updates. Only the last 20 readings are stored and displayed in the UI as a list. In the UI, there is also the summary stats and chart, as well as a button to allow users to toggle on and off active generation of new samples. 

### To run
To run, clone the repo, start an emulator, and run the app
