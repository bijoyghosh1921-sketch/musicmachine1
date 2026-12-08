import javax.sound.sampled.*;
public class SimpleTone{
    public static void main(String[] args) throws LineUnavailableException{
        double frequency=48.91;
        float sampleRate = 48000f;
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true,false);
        SourceDataLine line= AudioSystem.getSourceDataLine(format);
        line.open(format, 2048);
        line.start();
        double cutoff = 0.10;
        double duration = 2.0;
        double volume = 0.2;
        int arr[]= {12,-6,-6};
        for(double i=0.0; i<=36.0; i++){
            
         int totalSamples= (int) (duration*sampleRate);
        byte[] buffer = new byte[1024];
        double phase = 1.0;
        double filterState= 0.0;
        double drive=0.5;
        
       
        
        int bufIndex=0;
        
        for(int n=0; n<totalSamples; n++){
            double t = n / sampleRate;
            double rawWave = Math.max(-1.0, Math.min(1.0, 14.0 * ((2.0 * phase - 1.0) * (0.35 + 0.65 * Math.exp(-t * 1.5)) + 0.8 * Math.tan(2.0 * Math.PI * (phase - 0.03 * Math.exp(-t * 40.0))) - 0.15))) * Math.exp(-t * 0.45);

           filterState += (rawWave - filterState);
            double fade=0.5;
            int fadeSamples= (int) (0.01*sampleRate);
            if(n<fadeSamples){
                fade= (double) n/fadeSamples;
            }else if(n> totalSamples - fadeSamples){
                fade= (double) (totalSamples-n)/fadeSamples;
            }
            short pcm=(short) (filterState*fade*volume*Short.MAX_VALUE);
            buffer[bufIndex++]=(byte) (pcm&0xff);
            buffer[bufIndex++]= (byte) ((pcm>>8) & 0xff);
            
            if(bufIndex == buffer.length){
                line.write(buffer, 0, buffer.length);
                bufIndex=0;
            }
            
            phase+=frequency/sampleRate;
            if(phase>=1.0) phase-=1.0;
        }
        if(bufIndex>0){
            line.write(buffer,0,bufIndex);
        }
       
        frequency=frequency*Math.pow(2.0,arr[(int)i%3]/12.0);
    }
    line.drain();
    line.close();
}}
