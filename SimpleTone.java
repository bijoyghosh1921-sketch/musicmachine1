//Still experimenting
import javax.sound.sampled.*;
public class SimpleTone{
    public static void main(String[] args) throws LineUnavailableException{
        double frequency=16.35*4;
        for(double i=0.0; i<=36.0; i++){
            float sampleRate = 48000f;
        AudioFormat format = new AudioFormat(sampleRate, 16, 1, true,false);
        SourceDataLine line= AudioSystem.getSourceDataLine(format);
        line.open(format, 2048);
        line.start();
        
        
        double cutoff = 0.15;
        double duration = 0.5;
        double volume = 0.2;
        
        double phase = 0.0;
        double filterState= 0.0;
        int totalSamples= (int) (duration*sampleRate);
        byte[] buffer = new byte[1024];
        int bufIndex=0;
        
        for(int n=0; n<totalSamples; n++){
            double rawWave = 2.0*phase-1.0;
            filterState += cutoff*(rawWave - filterState);
            double fade=1.0;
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
        line.drain();
        line.close();
        frequency=frequency*Math.pow(2.0,2.0/12.0);
    }
}}
        
        
