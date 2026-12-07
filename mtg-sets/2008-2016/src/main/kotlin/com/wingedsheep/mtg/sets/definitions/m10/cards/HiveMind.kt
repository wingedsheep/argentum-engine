package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Hive Mind
 * {5}{U}
 * Enchantment
 * Whenever a player casts an instant or sorcery spell, each other player copies that spell. Each of
 * those players may choose new targets for their copy.
 *
 * Curse of Echoes' shape without the may: one loop over the players in turn order starting with the
 * active player (the 2009-10-01 ruling), skipping the caster ([Player.TriggeringPlayer]). Inside the
 * loop `Player.You` is the visited player, so [Effects.CopyTargetSpell]'s default copier makes that
 * player the copy's controller and the one who may choose its new targets. The last copy created
 * resolves first.
 */
val HiveMind = card("Hive Mind") {
    manaCost = "{5}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a player casts an instant or sorcery spell, each other player copies that spell. " +
        "Each of those players may choose new targets for their copy."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.InstantOrSorcery)
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.If(
                Conditions.Not(Conditions.PlayerIs(Player.You, Player.TriggeringPlayer)),
                Effects.CopyTargetSpell(target = EffectTarget.TriggeringEntity),
            ),
        )
        description = "Whenever a player casts an instant or sorcery spell, each other player copies that " +
            "spell. Each of those players may choose new targets for their copy."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "54"
        artist = "Steve Argyle"
        flavorText = "\"All consciousness is one, separated only by a thin veil of the physical.\"\n—Jace Beleren"
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88d50518-5cfc-45de-a125-acabf97b8743.jpg?1783942393"

        ruling("2009-10-01", "Hive Mind's effect is mandatory. Each other player must copy the spell whether they want to or not.")
        ruling("2009-10-01", "If a player casts an instant or sorcery spell, Hive Mind's ability triggers and is put on the stack on top of that spell. Hive Mind's ability will resolve first. When it does, it creates a number of copies of that spell equal to the number of players in the game minus one. First the player whose turn it is (or, if that's the player who cast the original spell, the player to that player's left) puts their copy on the stack, choosing new targets for it if they like. Then each other player in turn order does the same. The last copy put on the stack will be the first one that resolves. (Note that the very last thing to happen is that the original spell resolves.)")
        ruling("2009-10-01", "The copies that Hive Mind's ability creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell (like Hive Mind's ability itself) won't trigger.")
        ruling("2009-10-01", "If a copy says that it affects \"you,\" it affects the controller of the copy, not the controller of the original spell. Similarly, if a copy says that it affects an \"opponent,\" it affects an opponent of the copy's controller, not an opponent of the original spell's controller.")
    }
}
