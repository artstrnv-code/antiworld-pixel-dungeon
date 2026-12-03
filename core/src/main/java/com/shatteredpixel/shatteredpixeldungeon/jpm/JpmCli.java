// SPDX-License-Identifier: GPL-3.0-or-later
package com.shatteredpixel.shatteredpixeldungeon.jpm;
import java.io.*;
import java.nio.charset.StandardCharsets;
/** Standalone smoke-test entry point: no game engine classes are required. */
public final class JpmCli {
    public static void main(String[] args) throws IOException {
        BufferedReader in=new BufferedReader(new InputStreamReader(System.in,StandardCharsets.UTF_8));
        String code=args.length==0?in.readLine():String.join(" ",args);
        JpmInterpreter.Result r=new JpmInterpreter(JpmTestLibrary.create()).run(code,p->{try{if(!p.isEmpty())System.out.println(p);return in.readLine();}catch(IOException ex){throw new IllegalArgumentException("Input failed");}},System.out::println);
        if(!r.ok()){System.err.println(r.error);System.exit(1);}
    }
}
