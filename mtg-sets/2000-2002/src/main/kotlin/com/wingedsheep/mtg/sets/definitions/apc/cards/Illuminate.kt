package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Illuminate = card("Illuminate") {
    manaCost = "{X}{R}"
    colorIdentity = "UR"
    typeLine = "Sorcery"
    oracleText = "Kicker {2}{R} and/or {3}{U} (You may pay an additional {2}{R} and/or {3}{U} as you cast this " +
        "spell.)\n" +
        "Illuminate deals X damage to target creature. If this spell was kicked with its {2}{R} kicker, it " +
        "deals X damage to that creature's controller. If this spell was kicked with its {3}{U} kicker, " +
        "you draw X cards."

    keywordAbility(KeywordAbility.kicker("{2}{R}"))
    keywordAbility(KeywordAbility.kicker("{3}{U}"))

    spell {
        val creature = target(TargetFilter.Creature)
        val controller = EffectTarget.PlayerRef(Player.ControllerOf("that creature", creature))
        effect = Effects.Sentences(
            Effects.DealXDamage(creature),
            Effects.If(Conditions.WasKickedWithFirstKicker, Effects.DealXDamage(controller)),
            Effects.If(Conditions.WasKickedWithSecondKicker, Effects.DrawCards(DynamicAmounts.xValue()))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "63"
        artist = "Christopher Moeller"
        imageUri = "https://cards.scryfall.io/normal/front/c/e/ceef2761-7301-42de-8f54-49b8cd1e457b.jpg?1783945343"
        ruling("2024-11-08", "If a spell's kicker cost was paid, the spell is \"kicked.\"")
        ruling("2024-11-08", "The kicker ability doesn't let you pay a kicker cost more than once.")
        ruling("2024-11-08", "If you put a permanent with a kicker ability onto the battlefield without casting it, you can't kick it.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
        ruling("2024-11-08", "If a card or token enters as a copy of a permanent, the new permanent isn't kicked, even if the original was.")
        ruling("2024-11-08", "To determine a spell's total cost, start with the mana cost (or an alternative cost if another card's effect allows you to pay one instead), add any cost increases (such as kicker), then apply any cost reductions. The spell's mana value remains unchanged, no matter what the total cost to cast it was.")
    }
}
