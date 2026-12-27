package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Dovescape = card("Dovescape") {
    manaCost = "{3}{W/U}{W/U}{W/U}"
    colorIdentity = "WU"
    typeLine = "Enchantment"
    oracleText = "({W/U} can be paid with either {W} or {U}.)\n" +
        "Whenever a player casts a noncreature spell, counter that spell. That player creates X 1/1 white and " +
        "blue Bird creature tokens with flying, where X is the spell's mana value."

    triggeredAbility {
        trigger = Triggers.anyPlayer.casts(GameObjectFilter.Noncreature)
        effect = Effects.CounterTriggeringSpell() then
            Effects.CreateToken(
                count = DynamicAmounts.triggeringSpellManaValue(),
                power = 1,
                toughness = 1,
                colors = setOf(Color.WHITE, Color.BLUE),
                creatureTypes = setOf("Bird"),
                keywords = setOf(Keyword.FLYING),
                controller = EffectTarget.PlayerRef(Player.TriggeringPlayer),
                imageUri = "https://cards.scryfall.io/normal/front/a/8/a813c741-d0d4-48cd-9bbf-8a04a544ce8e.jpg?1783933515"
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "143"
        artist = "Shishizaru"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6e3d6e6-ac17-4d73-acac-089442de4af6.jpg?1783943389"
        ruling("2006-05-01", "The Bird tokens are created even if the spell isn't countered by Dovescape's ability. This may happen because the spell can't be countered, because it's already been countered, or because it's otherwise been removed from the stack by the time Dovescape's ability resolves.")
        ruling("2006-05-01", "If a split card is cast, Dovescape makes tokens equal to the mana value of the half that was cast.")
    }
}
