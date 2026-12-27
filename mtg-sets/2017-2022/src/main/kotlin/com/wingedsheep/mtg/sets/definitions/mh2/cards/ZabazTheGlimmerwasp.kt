package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.modular
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyCounterPlacement
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZabazTheGlimmerwasp = card("Zabaz, the Glimmerwasp") {
    manaCost = "{1}"
    colorIdentity = "RW"
    typeLine = "Legendary Artifact Creature — Insect"
    power = 0
    toughness = 0
    oracleText = "Modular 1\n" +
        "If a modular triggered ability would put one or more +1/+1 counters on a creature you control, that many plus one +1/+1 counters are put on it instead.\n" +
        "{R}: Destroy target artifact you control.\n" +
        "{W}: Zabaz gains flying until end of turn."

    modular(1)
    replacementEffect(ModifyCounterPlacement(fromKeyword = Keyword.MODULAR))

    activatedAbility {
        cost = Costs.Mana("{R}")
        val t = target(TargetFilter.Artifact.youControl())
        effect = Effects.Destroy(t)
    }

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "243"
        artist = "Jason Felix"
        imageUri = "https://cards.scryfall.io/normal/front/8/c/8c1cce91-7c81-45d9-bbec-b085e794791d.jpg?1783926799"
        ruling("2021-06-18", "If this creature gets enough -1/-1 counters put on it to cause it to go to the graveyard, modular will put a number of +1/+1 counters on the target artifact creature equal to the number of +1/+1 counters on this creature before it left the battlefield.")
        ruling("2021-06-18", "Zabaz the Glimmerwasp's replacement effect requires it to be on the battlefield to work. Notably, that means it won't increase the counters given by its own modular ability.")
    }
}
