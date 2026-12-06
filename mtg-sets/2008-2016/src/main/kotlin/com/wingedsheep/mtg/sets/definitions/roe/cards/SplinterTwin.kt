package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Splinter Twin
 * {2}{R}{R}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has "{T}: Create a token that's a copy of this creature, except it has haste.
 * Exile that token at the beginning of the next end step."
 *
 * The ability belongs to the enchanted creature (Dual Casting's [GrantActivatedAbility] shape), so
 * "this creature" is the ability's source: [Effects.CreateTokenCopyOfSelf], which copies the source's
 * last-known copiable values if it left the battlefield in response (per the ruling). Haste is a copy
 * exception, and the exile is the effect's own delayed trigger, so it happens regardless of who
 * controls the token or whether Splinter Twin is still around.
 */
val SplinterTwin = card("Splinter Twin") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"{T}: Create a token that's a copy of this creature, except it has haste. " +
        "Exile that token at the beginning of the next end step.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                effect = Effects.CreateTokenCopyOfSelf(
                    exceptions = CopyExceptions(addedKeywords = setOf(Keyword.HASTE)),
                    exileAtStep = Step.END,
                )
            }
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "165"
        artist = "Goran Josic"
        flavorText = "\"I know just the person for that job.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f8f22fb-7291-4517-9b15-e98501f2856b.jpg?1783941970"
        ruling("2013-07-01", "If the enchanted creature is legendary, you will have to put either the original creature or the token into the graveyard as a state-based action.")
        ruling("2010-06-15", "The token that's put onto the battlefield copies exactly what's printed on the enchanted creature (unless that creature is copying something else or it's a token; see below), plus it has haste. It doesn't copy whether the enchanted creature is tapped or untapped, whether it has any counters on it or Auras attached to it, or whether it's been affected by any noncopy effects that changed its power, toughness, types, color, or so on. In particular, it doesn't copy the ability granted to the enchanted creature by Splinter Twin.")
        ruling("2010-06-15", "If the enchanted creature is copying something else when the ability resolves (for example, if it's a Renegade Doppelganger), then the token enters as a copy of whatever the enchanted creature is copying, plus it has haste.")
        ruling("2010-06-15", "If the enchanted creature is a token, the new token copies the characteristics of the original token as stated by the effect that put it onto the battlefield, plus it has haste.")
        ruling("2010-06-15", "If the enchanted creature has {X} in its mana cost (such as Protean Hydra), X is considered to be zero.")
        ruling("2010-06-15", "Any \"enters\" abilities of the enchanted creature will trigger when the token is put onto the battlefield. Any \"as [this creature] enters\" or \"[this creature] enters with\" abilities of the enchanted creature will also work.")
        ruling("2010-06-15", "Splinter Twin grants an activated ability to the enchanted creature. That creature's controller (who is not necessarily the Aura's controller) can activate it. The creature's controller is the player who gets the token.")
        ruling("2010-06-15", "If you activate the ability and the enchanted creature leaves the battlefield before the ability resolves, you still get a token. The enchanted creature's last existence on the battlefield is checked to see what it was (specifically, if it was itself or if it was copying something else).")
        ruling("2010-06-15", "The token is exiled at the beginning of the next end step regardless of who controls it at that time, or whether Splinter Twin or the enchanted creature is still on the battlefield at that time.")
        ruling("2010-06-15", "If the ability is activated during a turn's end step, the token will be exiled at the beginning of the following turn's end step.")
        ruling("2010-06-15", "If the token isn't exiled when the delayed triggered ability resolves (due to Stifle, perhaps), it remains on the battlefield indefinitely. It continues to have haste.")
        ruling("2010-06-15", "The token will not be kicked, even if the creature it's copying was.")
    }
}
