
import speech_recognition as sr
from langgraph.checkpoint.mongodb import MongoDBSaver
import os
from gtts import gTTS
from graph import create_chat_graph
import win32com.client
MONGODB_URL = "mongodb://admin:admin@localhost:27017"
config = {
        "configurable":{"thread_id":"15"},
          "recursion_limit":6
           }


def main():
    with MongoDBSaver.from_conn_string(MONGODB_URL) as checkpointer:
        graph_with_mongo = create_chat_graph(checkpointer=checkpointer)
        r = sr.Recognizer()
        with sr.Microphone() as source:
            r.pause_threshold = 2
            while True:
                print("Say something!")
                audio = r.listen(source)
                
                print("Processing audio...")
                sst = r.recognize_google(audio)
                print("You said:",sst)
            
                for events in graph_with_mongo.stream({"messages":[{"role":"user","content":sst}]},config,stream_mode="values"):
                    if "messages" in events and events["messages"]:
                        last_msg = events["messages"][-1]
                        last_msg.pretty_print()
                        if last_msg.type == "ai":
                            if isinstance(last_msg.content, list):
                                parts = []

                                for item in last_msg.content:
                                    if isinstance(item,dict):
                                        if item.get("type") == "text":
                                            parts.append(item.get("text",""))
                                    elif isinstance(item,str):
                                        parts.append(item)
                                text = " ".join(parts)
                            else:
                                text = str(last_msg.content)

                            if text.strip():
                                speak(text)

speaker = win32com.client.Dispatch("SAPI.SpVoice")
speaker.Rate = -1
speaker.Volume = 100

voices = speaker.GetVoices()
if voices.Count > 1:
    speaker.Voice = voices.Item(1)


def speak(text):
    if not isinstance(text, str):
        text = str(text)
    if not text.strip():
        return

    speaker.Speak(text)

main()