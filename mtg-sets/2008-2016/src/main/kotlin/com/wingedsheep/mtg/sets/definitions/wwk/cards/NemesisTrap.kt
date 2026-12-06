package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nemesis Trap (Worldwake #61)
 * {4}{B}{B}
 * Instant — Trap
 *
 * If a white creature is attacking, you may pay {B}{B} rather than pay this spell's mana cost.
 * Exile target attacking creature. Create a token that's a copy of that creature. Exile it at the
 * beginning of the next end step.
 *
 * The trap condition is any white attacking creature on the battlefield (either side), and the
 * cheap cast may target any attacker, not just the white one (ruling). The token copies the exiled
 * creature through its last-known copiable values — the exile has already moved it, so
 * [Effects.CreateTokenCopyOfTarget] reads the departed permanent's snapshot (a Clone is copied as
 * what it was copying, a token as its original characteristics). You control the token; the
 * "exile it" is a delayed trigger created by the spell, not an ability granted to the token.
 */
val NemesisTrap = card("Nemesis Trap") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Instant — Trap"
    oracleText = "If a white creature is attacking, you may pay {B}{B} rather than pay this spell's mana cost.\n" +
        "Exile target attacking creature. Create a token that's a copy of that creature. " +
        "Exile it at the beginning of the next end step."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{B}{B}"),
        condition = Conditions.AnyPlayerControls(GameObjectFilter.Creature.withColor(Color.WHITE).attacking())
    )

    spell {
        val creature = target(TargetFilter.AttackingCreature)
        effect = Effects.Exile(creature) then
            Effects.CreateTokenCopyOfTarget(creature, exileAtStep = Step.END)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "61"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20a9f5cb-3139-4c6e-a2d4-69e1659b8db2.jpg?1783942055"
        ruling("2010-03-01", "If you cast Nemesis Trap for {B}{B}, you may still target any attacking creature, not just the white attacking creature.")
        ruling("2010-03-01", "An \"attacking creature\" is one that has been declared as an attacker this combat, or one that was put onto the battlefield attacking this combat. Unless that creature leaves combat, it continues to be an attacking creature through the end of combat step, even if the player it was attacking has left the game, or the planeswalker it was attacking has left combat.")
        ruling("2010-03-01", "If you cast Nemesis Trap during your opponent's declare attackers step, you'll put the token onto the battlefield before the declare blockers step begins and you can block with it this combat. If you cast Nemesis Trap later in the combat phase a, you won't be able to block with the token.")
        ruling("2010-03-01", "The token you put onto the battlefield copies exactly what was printed on the exiled creature and nothing more (unless it was copying something else or it was a token; see below). It doesn't copy whether the exiled creature was tapped or untapped, whether it had any counters on it or Auras attached to it, or any non-copy effects that changed its power, toughness, types, color, or so on. For example, if Nemesis Trap targets an animated Celestial Colonnade, the token you put onto the battlefield will be a Celestial Colonnade that's just a land. (Because of this, Nemesis Trap has received minor errata to specify that you put a token, not a \"creature token,\" onto the battlefield.)")
        ruling("2010-03-01", "If the exiled creature was copying something else (for example, if it was a Jwari Shapeshifter), then your token enters as a copy of whatever the exiled creature was copying.")
        ruling("2010-03-01", "If the exiled creature was a token, your token copies the original characteristics of that token as stated by the effect that put it onto the battlefield.")
        ruling("2010-03-01", "If the exiled creature has {X} in its mana cost (such as Protean Hydra), X is considered to be zero.")
        ruling("2010-03-01", "Any \"enters\" abilities of the exiled creature will trigger when the token is put onto the battlefield. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the chosen creature will also work.")
        ruling("2010-03-01", "If the targeted creature is an illegal target by the time Nemesis Trap resolves, the entire spell doesn't resolve. You won't get a token.")
    }
}
