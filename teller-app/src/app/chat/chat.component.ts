import { Component } from '@angular/core';
import { ChatService } from '../services/chat.service';

interface ChatMessage {
  text: string;
  fromUser: boolean;
}

@Component({
  selector: 'app-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.css']
})
export class ChatComponent {
  userMessage = '';
  messages: ChatMessage[] = [];
  private eventSourceSubscription: any;

  constructor(private chatService: ChatService) {}

  sendMessage() {
    if (!this.userMessage.trim()) return;
    const userMsg = this.userMessage;
    this.messages.push({ text: userMsg, fromUser: true });
    this.userMessage = '';

    let botMsg = { text: '', fromUser: false };
    this.messages.push(botMsg);

    if (this.eventSourceSubscription) {
      this.eventSourceSubscription.unsubscribe();
    }

    this.eventSourceSubscription = this.chatService.sendMessageStream(userMsg).subscribe({
      next: (chunk: string) => {
        // Handle SSE-style 'data:' lines
        const lines = chunk.split('\n');
        for (const line of lines) {
          if (line.startsWith('data:')) {
            const data = line.slice(5).trim();
            if (data) {
              botMsg.text += data + ' ';
            }
          }
        }
      },
      error: (err: any) => {
        botMsg.text += '\n[Error: Could not connect or stream ended]';
      },
      complete: () => {}
    });
  }
}
