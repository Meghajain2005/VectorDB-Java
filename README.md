# VectorDB Java & RAG Control Center

A lightweight, in-memory Java vector database engine and Retrieval-Augmented Generation (RAG) platform integrated with local Ollama LLMs and an interactive browser dashboard.

## Features

* **In-Memory Vector Search**: Fast indexing and retrieval supporting Cosine Similarity and Euclidean Distance.
* **Local AI Integration**: Connects directly to local Ollama models (`nomic-embed-text` for embeddings, `llama3.2` for generation).
* **Text Chunking**: Automatically splits documents into overlapping chunks for context retrieval.
* **Interactive Dashboard**: Built-in HTTP server serving a web interface with real-time vector visualization via Chart.js.

## Tech Stack

* **Backend**: Java (HTTP Server, Custom Vector Math, HNSW/Search Indexing)
* **Frontend**: HTML5, CSS3, JavaScript, Chart.js
* **AI Infrastructure**: Ollama (`nomic-embed-text`, `llama3.2`)

## Project Structure