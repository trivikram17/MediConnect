const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8081/api';

export interface ChatMessage {
  role: 'system' | 'user' | 'assistant';
  content: string;
}

export class GroqChatService {
  static async sendMessage(userMessage: string, conversationHistory: ChatMessage[] = []): Promise<string> {
    try {
      const combinedMessage = this.buildMessage(userMessage, conversationHistory);
      const response = await fetch(`${API_URL}/ai/chat`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ message: combinedMessage }),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(`HTTP ${response.status}: ${errorText}`);
      }

      const data = await response.json();
      const aiResponse = data?.response;

      if (!aiResponse) {
        throw new Error('No response received from AI service');
      }

      return aiResponse;
    } catch (error) {
      console.error('AI service error details:', {
        error,
        message: error instanceof Error ? error.message : 'Unknown error',
        stack: error instanceof Error ? error.stack : undefined,
      });

      if (error instanceof Error) {
        if (error.message.includes('fetch') || error.message.includes('network')) {
          return '🌐 Network connectivity issue. Please try again.';
        }
        if (error.message.includes('404')) {
          return '❌ AI endpoint not found. Please verify your backend URL.';
        }
      }

      return "I apologize, but I'm experiencing technical difficulties right now. Please try again later.";
    }
  }

  static async isApiKeyConfigured(): Promise<boolean> {
    const apiUrl = import.meta.env.VITE_API_URL;
    return Boolean(apiUrl);
  }

  static async testConnection(): Promise<{ success: boolean; message: string }> {
    try {
      const response = await fetch(`${API_URL}/ai/chat`, {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify({ message: 'Connection test' }),
      });

      if (!response.ok) {
        return { success: false, message: `HTTP ${response.status}` };
      }

      const data = await response.json();
      return { success: Boolean(data?.response), message: 'AI connection successful' };
    } catch (error) {
      return {
        success: false,
        message: `Connection failed: ${error instanceof Error ? error.message : 'Unknown error'}`,
      };
    }
  }

  private static buildMessage(userMessage: string, conversationHistory: ChatMessage[]): string {
    if (!conversationHistory.length) {
      return userMessage;
    }

    const historyText = conversationHistory
      .map((message) => `${message.role.toUpperCase()}: ${message.content}`)
      .join('\n');

    return `Conversation history:\n${historyText}\n\nUser message: ${userMessage}`;
  }
}