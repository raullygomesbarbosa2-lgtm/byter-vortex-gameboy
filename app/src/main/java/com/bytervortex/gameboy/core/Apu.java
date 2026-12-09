package com.bytervortex.gameboy.core;

/** Lightweight DMG square/noise PCM generator. Hardware mixing and envelope timing remain approximate. */
public final class Apu {
 private static final int RATE=22050;private final Bus b;private double phase1=0,phase2=0;private int lfsr=0x7fff;private double sampleCarry=0;
 public Apu(Bus bus){b=bus;}
 public short[] render(int cpuCycles){int n=(int)(sampleCarry+cpuCycles*(RATE/4194304.0));sampleCarry+=cpuCycles*(RATE/4194304.0)-n;short[] out=new short[Math.max(0,n)];if((b.io[0x26]&0x80)==0)return out;for(int i=0;i<out.length;i++){double s=0;int nr=(b.io[0x26]&255);if((nr&1)!=0)s+=square(0,1,2);if((nr&2)!=0)s+=square(0,6,7);if((nr&8)!=0){lfsr=(lfsr>>>1)|((((lfsr^(lfsr>>>1))&1))<<14);s+=((lfsr&1)==0?1:-1)*(b.io[0x12]&15)/15.0*0.16;}out[i]=(short)Math.max(-32767,Math.min(32767,s*9500));}return out;}
 private double square(int freqReg,int dutyReg,int envReg){int f=((b.io[(freqReg==0)?0x14:0x19]&7)<<8)|(b.io[(freqReg==0)?0x13:0x18]&255);double hz=131072.0/(2048-Math.max(1,f));double[] duty={0.125,0.25,0.5,0.75};double d=duty[(b.io[dutyReg]&0xc0)>>6];double p=(freqReg==0?phase1:phase2)+hz/RATE;p-=Math.floor(p);if(freqReg==0)phase1=p;else phase2=p;int env=b.io[envReg]&255;double vol=((env>>4)&15)/15.0;return (p<d?1:-1)*vol*0.18;}
}
