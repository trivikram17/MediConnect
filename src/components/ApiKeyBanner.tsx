import { AlertCircle, X } from "lucide-react";
import { useState, useEffect } from "react";
import { Alert, AlertDescription, AlertTitle } from "@/components/ui/alert";
import { Button } from "@/components/ui/button";

export const ApiKeyBanner = () => {
  const [isVisible, setIsVisible] = useState(false);
  const [isDismissed, setIsDismissed] = useState(false);

  useEffect(() => {
    // Check if backend API is configured
    const apiUrl = import.meta.env.VITE_API_URL;
    const isConfigured = Boolean(apiUrl);
    
    // Check if user has dismissed the banner in this session
    const dismissed = sessionStorage.getItem('apiKeyBannerDismissed') === 'true';
    
    setIsVisible(!isConfigured && !dismissed);
  }, []);

  const handleDismiss = () => {
    setIsDismissed(true);
    setIsVisible(false);
    sessionStorage.setItem('apiKeyBannerDismissed', 'true');
  };

  if (!isVisible || isDismissed) return null;

  return (
    <div className="fixed bottom-4 right-4 z-50 max-w-md">
      <Alert variant="destructive" className="shadow-lg border-2">
        <AlertCircle className="h-5 w-5" />
        <AlertTitle className="flex items-center justify-between">
          AI Services Not Configured
          <Button
            variant="ghost"
            size="icon"
            className="h-6 w-6 -mr-2"
            onClick={handleDismiss}
          >
            <X className="h-4 w-4" />
          </Button>
        </AlertTitle>
        <AlertDescription className="text-sm">
          <p className="mb-2">
            Configure the <strong>backend API URL</strong> to enable AI features:
          </p>
          <ol className="list-decimal list-inside space-y-1 text-xs">
            <li>Set <code className="bg-black/20 px-1 rounded">VITE_API_URL</code> in your environment</li>
            <li>Use your Render backend URL + <code className="bg-black/20 px-1 rounded">/api</code></li>
            <li>Redeploy the frontend</li>
          </ol>
          <p className="mt-2 text-xs opacity-90">
            See <code className="bg-black/20 px-1 rounded">SETUP_AI_SERVICES.md</code> for detailed instructions
          </p>
        </AlertDescription>
      </Alert>
    </div>
  );
};
