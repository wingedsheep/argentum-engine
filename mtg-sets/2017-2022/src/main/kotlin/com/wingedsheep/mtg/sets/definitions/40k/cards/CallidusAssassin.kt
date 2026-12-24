package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.CopyExceptions
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CallidusAssassin = card("Callidus Assassin") {
    manaCost = "{4}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Creature — Human Shapeshifter Assassin"
    power = 3
    toughness = 3
    oracleText = "Flash\n" +
        "Polymorphine — You may have this creature enter tapped as a copy of any creature on the " +
        "battlefield, except it has \"When this creature enters, destroy up to one other target creature " +
        "with the same name as this creature.\""

    keywords(Keyword.FLASH)

    replacementEffect(
        EntersAsCopy(
            optional = true,
            copyFilter = GameObjectFilter.Creature,
            tappedIfCopied = true,
            exceptions = CopyExceptions(
                addedTriggeredAbilities = listOf(TriggeredAbility.create(
                    trigger = Triggers.self.enters(),
                    targetRequirement = TargetObject(
                        filter = TargetFilter.Creature.other().sharingNameWith(EffectTarget.Self),
                        optional = true
                    ),
                    effect = Effects.Destroy(EffectTarget.ContextTarget(0))
                ))
            )
        )
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "109"
        artist = "Bryan Sola"
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18a5e38a-6c8c-427f-9143-59212e711f1c.jpg?1783920861"
        ruling("2022-10-07", "Any enters-the-battlefield abilities of the copied creature will trigger when Callidus Assassin enters the battlefield. You get to choose the order of those abilities and the triggered ability it has due to its copy effect. Any \"as [this creature] enters the battlefield\" or \"[this creature] enters the battlefield with\" abilities of the chosen creature will also work.")
        ruling("2022-10-07", "If the chosen creature is copying something else (for example, if the chosen creature is another Callidus Assassin), then your Callidus Assassin enters the battlefield as whatever the chosen creature copied.")
        ruling("2022-10-07", "You can choose not to copy anything. In that case, Callidus Assassin enters the battlefield as a 3/3 creature. Notably, it does not have \"When this creature enters the battlefield, destroy up to one other target creature with the same name as this creature.\"")
        ruling("2022-10-07", "The triggered ability that Callidus Assassin has is part of its copy effect and is a copiable value that other effects may copy.")
        ruling("2022-10-07", "Callidus Assassin copies exactly what was printed on the original creature (unless that creature is copying something else or is a token; see below) and it has the triggered ability. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or any Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, or so on.")
        ruling("2022-10-07", "If the chosen creature is a token, Callidus Assassin copies the original characteristics of that token as stated by the effect that created the token. Callidus Assassin is not a token in this case.")
        ruling("2022-10-07", "If Callidus Assassin somehow enters the battlefield at the same time as another creature, Callidus Assassin can't become a copy of that creature. You may choose only a creature that's already on the battlefield.")
    }
}
