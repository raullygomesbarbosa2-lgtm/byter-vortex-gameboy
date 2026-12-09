package com.bytervortex.gameboy.core;

import java.util.Arrays;

/** DMG address bus, boot-state registers, joypad, timer and OAM DMA. */
public final class Bus {
    public final byte[] vram=new byte[0x2000],oam=new byte[160],wram=new byte[0x2000],hram=new byte[127],io=new byte[128];
    private final Cartridge cart; private int joy=0xff, divCounter=0, timerCounter=0; private boolean bootDisabled=true;
    public boolean vblank=false,statIrq=false,timerIrq=false,joyIrq=false;
    public Bus(Cartridge c){cart=c;io[0x00]=(byte)0xcf;io[0x40]=(byte)0x91;io[0x47]=(byte)0xfc;io[0x48]=(byte)0xff;io[0x49]=(byte)0xff;io[0x0f]=(byte)0xe1;io[0x41]=(byte)0x85;}
    public int read(int a){a&=65535;if(a<0x8000)return cart.read(a);if(a<0xa000)return vram[a-0x8000]&255;if(a<0xc000)return cart.read(a);if(a<0xe000)return wram[(a-0xc000)&0x1fff]&255;if(a<0xfe00)return read(a-0x2000);if(a<0xfea0)return oam[a-0xfe00]&255;if(a<0xff00)return 0xff;if(a<0xff80){int n=a-0xff00;if(n==0x00)return (io[n]&0x30)|(joy&0x0f)|0xc0;if(n==0x04)return (divCounter>>8)&255;if(n==0x0f)return (io[n]&31)|0xe0;if(n==0x41)return (io[n]&0x7f)|0x80;return io[n]&255;}if(a<0xffff)return hram[a-0xff80]&255;return io[0x7f]&255;}
    public void write(int a,int v){a&=65535;v&=255;if(a<0x8000||a>=0xa000&&a<0xc000){cart.write(a,v);return;}if(a<0xa000){vram[a-0x8000]=(byte)v;return;}if(a<0xe000){wram[(a-0xc000)&0x1fff]=(byte)v;return;}if(a<0xfe00){write(a-0x2000,v);return;}if(a<0xfea0){oam[a-0xfe00]=(byte)v;return;}if(a<0xff00)return;if(a<0xff80){int n=a-0xff00;if(n==0x04){divCounter=0;return;}if(n==0x07){io[n]=(byte)v;timerCounter=0;return;}if(n==0x46){int src=v<<8;for(int i=0;i<160;i++)oam[i]=(byte)read((src+i)&65535);return;}if(n==0x00){int old=read(0xff00)&15;io[n]=(byte)((io[n]&0xcf)|(v&0x30));int now=read(0xff00)&15;if((old&~now)!=0){joyIrq=true;requestInterrupt(4);}return;}if(n==0x0f){io[n]=(byte)(v|0xe0);return;}if(n==0x50){bootDisabled=true;return;}io[n]=(byte)v;return;}if(a<0xffff)hram[a-0xff80]=(byte)v;else io[0x7f]=(byte)v;}
    public void setButtons(int pressedMask){int old=read(0xff00)&15;joy=(~pressedMask)&15;if((old&~(read(0xff00)&15))!=0){joyIrq=true;requestInterrupt(4);}}
    public void tick(int cycles){for(int i=0;i<cycles;i++){boolean old=timerSignal();divCounter=(divCounter+1)&0xffff;if(old&&!timerSignal())incrementTima();}}\n    private boolean timerSignal(){int tac=io[0x07]&255;if((tac&4)==0)return false;int[] bits={9,3,5,7};return ((divCounter>>bits[tac&3])&1)!=0;}\n    private void incrementTima(){int t=io[0x05]&255;if(t==255){io[0x05]=io[0x06];requestInterrupt(2);}else io[0x05]=(byte)(t+1);}
    public int interruptFlags(){return io[0x0f]&31;}public int interruptEnable(){return io[0x7f]&255;}public void clearInterrupt(int bit){io[0x0f]=(byte)((io[0x0f]&~(1<<bit))|0xe0);}public void requestInterrupt(int bit){io[0x0f]=(byte)((io[0x0f]|(1<<bit))|0xe0);}
}
