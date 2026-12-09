package com.bytervortex.gameboy.core;

import java.io.*;
import java.util.Arrays;

/** DMG cartridge loader and common MBC memory banking. */
public final class Cartridge {
    private final byte[] rom;
    private final byte[] ram;
    private final int type, romBanks;
    private int romBank=1, ramBank=0, mode=0, mbc2Bank=1;
    private boolean ramEnabled=false;
    public final String title;
    public Cartridge(byte[] data) throws IOException {
        if(data==null || data.length<0x150) throw new IOException("ROM curta ou inválida");
        rom=Arrays.copyOf(data,data.length); type=rom[0x147]&255;
        romBanks=Math.max(2,(int)Math.ceil(data.length/16384.0));
        int ramSize=ramSize(rom[0x149]&255);
        if(type==5||type==6) ramSize=512;
        ram=new byte[ramSize];
        String t=new String(rom,0x134,Math.min(16,0x144-0x134),java.nio.charset.StandardCharsets.US_ASCII);
        title=t.replaceAll("[^\\x20-\\x7E]"," ").trim();
    }
    private static int ramSize(int code){switch(code){case 1:return 2048;case 2:return 8192;case 3:return 32768;case 4:return 131072;case 5:return 65536;default:return 0;}}
    public int read(int a){a&=0xffff;if(a<0x4000)return rom[(a%rom.length)]&255;if(a<0x8000){int b=bank();return rom[(b*0x4000+(a&0x3fff))%rom.length]&255;}if(a>=0xa000&&a<0xc000&&ramEnabled&&ram.length>0){int ix=(ramBank*0x2000+(a&0x1fff))%ram.length;return (type==5||type==6)?(ram[ix]&15)|0xf0:ram[ix]&255;}return 0xff;}
    private int bank(){int b=(type==5||type==6)?mbc2Bank:romBank;return Math.floorMod(b,romBanks);}
    public void write(int a,int v){a&=0xffff;v&=255;if(a<0x8000){switch(type){case 0:case 8:case 9:break;case 5:case 6: if(a<0x2000){if((a&0x100)==0)ramEnabled=(v&15)==10;}else if(a<0x4000){if((a&0x100)!=0)mbc2Bank=Math.max(1,v&15);}break;case 1:case 2:case 3: if(a<0x2000)ramEnabled=(v&15)==10;else if(a<0x4000)romBank=(romBank&0x60)|(v&31);else if(a<0x6000){if(mode==0)romBank=(romBank&31)|((v&3)<<5);else ramBank=v&3;}else mode=v&1;break;case 0x19:case 0x1a:case 0x1b:case 0x1c:case 0x1d:case 0x1e: if(a<0x2000)ramEnabled=(v&15)==10;else if(a<0x3000)romBank=(romBank&0x100)|v;else if(a<0x4000)romBank=(romBank&255)|((v&1)<<8);else if(a<0x6000)ramBank=v&15;break;default: if(a<0x2000)ramEnabled=(v&15)==10;else if(a<0x4000)romBank=Math.max(1,v&127);}}
        else if(a>=0xa000&&a<0xc000&&ramEnabled&&ram.length>0){int ix=(ramBank*0x2000+(a&0x1fff))%ram.length;ram[ix]=(byte)((type==5||type==6)?v&15:v);}}
    public byte[] saveRam(){return Arrays.copyOf(ram,ram.length);} public void loadRam(byte[] d){if(d!=null)System.arraycopy(d,0,ram,0,Math.min(d.length,ram.length));} public boolean hasRam(){return ram.length>0;} public String getTitle(){return title.isEmpty()?"Game Boy ROM":title;}
}
