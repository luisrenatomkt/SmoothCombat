package com.smoothcombat.command;

import com.smoothcombat.animation.CurveType;
import com.smoothcombat.config.SmoothCombatConfig;
import com.smoothcombat.util.ChatUtil;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.WrongUsageException;
import net.minecraft.util.BlockPos;

import java.util.List;

/**
 * Comando local /smoothcombat. Comandos registrados no ClientCommandHandler nao sao enviados ao
 * servidor.
 */
public class SmoothCombatCommand extends CommandBase {

    private static final String USAGE =
            "/smoothcombat <on|off|toggle|status|reset|smoothness <0-1>|curve <SOFT_LANDING|SMOOTHSTEP>>";

    @Override
    public String getCommandName() {
        return "smoothcombat";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return USAGE;
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0; // comando 100% local
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0 || "status".equalsIgnoreCase(args[0])) {
            printStatus();
            return;
        }
        String sub = args[0].toLowerCase();
        if ("on".equals(sub)) {
            SmoothCombatConfig.setEnabled(true);
            printStatus();
        } else if ("off".equals(sub)) {
            SmoothCombatConfig.setEnabled(false);
            printStatus();
        } else if ("toggle".equals(sub)) {
            SmoothCombatConfig.setEnabled(!SmoothCombatConfig.enabled);
            printStatus();
        } else if ("reset".equals(sub)) {
            SmoothCombatConfig.resetToDefaults();
            ChatUtil.send("Configuracoes restauradas para o padrao.");
            printStatus();
        } else if ("smoothness".equals(sub)) {
            if (args.length < 2) {
                throw new WrongUsageException(USAGE);
            }
            double value;
            try {
                value = Double.parseDouble(args[1].replace(',', '.'));
            } catch (NumberFormatException e) {
                throw new WrongUsageException(USAGE);
            }
            SmoothCombatConfig.setSmoothness(value); // limitado a 0..1 internamente
            printStatus();
        } else if ("curve".equals(sub)) {
            if (args.length < 2) {
                throw new WrongUsageException(USAGE);
            }
            SmoothCombatConfig.setCurve(CurveType.fromName(args[1]));
            printStatus();
        } else {
            throw new WrongUsageException(USAGE);
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args,
                    "on", "off", "toggle", "status", "reset", "smoothness", "curve");
        }
        if (args.length == 2 && "curve".equalsIgnoreCase(args[0])) {
            return getListOfStringsMatchingLastWord(args, CurveType.names());
        }
        return null;
    }

    private static void printStatus() {
        ChatUtil.send((SmoothCombatConfig.enabled ? "\u00a7aON" : "\u00a7cOFF")
                + "\u00a7r | smoothness=" + String.format(java.util.Locale.ROOT, "%.2f", SmoothCombatConfig.smoothness)
                + " | curve=" + SmoothCombatConfig.curve.name()
                + " | firstPerson=" + SmoothCombatConfig.firstPerson
                + " | thirdPerson=" + SmoothCombatConfig.thirdPerson);
    }
}
