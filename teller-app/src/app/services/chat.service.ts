import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private apiUrl = 'http://localhost:8088/api/chat/stream';

  constructor() {}

  sendMessageStream(message: string): Observable<string> {
    return new Observable<string>(observer => {
      fetch(this.apiUrl, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ message }),
      }).then(response => {
        if (!response.body) {
          observer.error('No response body');
          return;
        }
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        function read() {
          reader.read().then(({ done, value }) => {
            if (done) {
              if (buffer) observer.next(buffer);
              observer.complete();
              return;
            }
            const chunk = decoder.decode(value, { stream: true });
            buffer += chunk;
            // Try to emit each line (assuming backend sends JSON lines)
            let lines = buffer.split('\n');
            buffer = lines.pop() || '';
            for (const line of lines) {
              if (line.trim()) observer.next(line);
            }
            read();
          }).catch(err => {
            observer.error(err);
          });
        }
        read();
      }).catch(err => {
        observer.error(err);
      });
    });
  }
}
