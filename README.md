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
Copy and paste the text block below directly into your **`README.md`** file:

```markdown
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


```

VectorDB-Java/
├── bin/                   # Compiled Java binary class files
├── src/                   # Java source files
│   ├── DocumentDB.java    # In-memory document & chunk storage management
│   ├── HNSWIndex.java     # Vector indexing, search graph, & nearest-neighbor logic
│   ├── Main.java          # HTTP server routing, request handlers, & REST API
│   ├── OllamaClient.java  # Client communicating with local Ollama REST APIs
│   ├── TextChunker.java   # Utility for splitting documents into overlapping chunks
│   ├── VectorItem.java    # Data structure holding vectors, IDs, and metadata
│   └── VectorMath.java    # Core mathematical calculations (Cosine Similarity, Euclidean Distance)
├── static/                # Web application assets
│   └── index.html         # Interactive Control Center Dashboard UI
├── .gitignore             # Version control exclusions
└── README.md              # Project documentation

```

## Quick Start

1. **Start Ollama & Pull Models**:
   ```bash
   ollama pull nomic-embed-text
   ollama pull llama3.2

```

2. **Compile Java Source Files**:
```bash
javac -d bin src/*.java

```


3. **Start the Server**:
```bash
java -cp bin src.Main

```


4. **Open Dashboard**:
Navigate to `http://localhost:8080` in your web browser.

```

```