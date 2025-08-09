package main

import (
	"log"
	"math/rand"
	"sync"
	"time"
)

type Ride struct {
	ID int
}

type TaskQueue struct {
	queue []Ride
	lock  sync.Mutex
}

func (q *TaskQueue) AddTask(r Ride) {
	q.lock.Lock()
	defer q.lock.Unlock()
	q.queue = append(q.queue, r)
}

func (q *TaskQueue) GetTask() (Ride, bool) {
	q.lock.Lock()
	defer q.lock.Unlock()
	if len(q.queue) == 0 {
		return Ride{}, false
	}
	ride := q.queue[0]
	q.queue = q.queue[1:]
	return ride, true
}

func rideProcessor(id int, q *TaskQueue, wg *sync.WaitGroup) {
	defer wg.Done()
	for {
		ride, ok := q.GetTask()
		if !ok {
			log.Printf("Worker %d: no more rides to process", id)
			return
		}
		log.Printf("Worker %d: processing ride ID %d", id, ride.ID)
		time.Sleep(time.Duration(rand.Intn(300)+200) * time.Millisecond) // Simulate work
	}
}

func main() {
	rand.Seed(time.Now().UnixNano())
	log.Println("Starting Ride Sharing System...")

	var wg sync.WaitGroup
	taskQueue := &TaskQueue{}

	for i := 1; i <= 10; i++ {
		taskQueue.AddTask(Ride{ID: i})
	}

	for i := 1; i <= 3; i++ {
		wg.Add(1)
		go rideProcessor(i, taskQueue, &wg)
	}

	wg.Wait()
	log.Println("All rides processed.")
}
