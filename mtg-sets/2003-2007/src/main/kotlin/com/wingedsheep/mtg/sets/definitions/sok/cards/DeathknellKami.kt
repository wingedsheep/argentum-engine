package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.soulshift
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DeathknellKami = card("Deathknell Kami") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Spirit"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "{2}: This creature gets +1/+1 until end of turn. Sacrifice it at the beginning of the next end step.\n" +
        "Soulshift 1 (When this creature dies, you may return target Spirit card with mana value 1 or less from your graveyard to your hand.)"

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
            Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.SacrificeTarget(EffectTarget.Self))
    }

    soulshift(1)

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Puddnhead"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09535c14-ae50-4528-b9db-7eacee14e3fa.jpg?1783944157"
    }
}
