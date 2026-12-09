package com.bytervortex.gameboy.core;

import java.io.IOException;

/** Owns one running DMG instance. Executes at the original 4.194304 MHz clock. */
public final class GameBoy {
 public final Cartridge cartridge;public final Bus bus;public final Cpu cpu;public final Ppu ppu;public final Apu apu;private int frameCycles=0;
 public GameBoy(byte[] rom)throws IOException{cartridge=new Cartridge(rom);bus=new Bus(cartridge);cpu=new Cpu(bus);ppu=new Ppu(bus);apu=new Apu(bus);}
 public synchronized short[] runFrame(){frameCycles=0;while(frameCycles<70224){int c=cpu.step();ppu.tick(c);frameCycles+=c;}return apu.render(frameCycles);}
 public synchronized void setButtons(int pressedMask){bus.setButtons(pressedMask);}public synchronized byte[] getSaveRam(){return cartridge.saveRam();}public synchronized void loadSaveRam(byte[] data){cartridge.loadRam(data);}
}
