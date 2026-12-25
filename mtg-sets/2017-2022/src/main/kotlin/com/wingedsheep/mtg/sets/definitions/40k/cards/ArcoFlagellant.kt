package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ArcoFlagellant = card("Arco-Flagellant") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human"
    power = 3
    toughness = 1
    oracleText = "Squad {2} (As an additional cost to cast this spell, you may pay {2} any number of times. When " +
        "this creature enters, create that many tokens that are copies of it.)\n" +
        "This creature can't block.\n" +
        "Endurant — Pay 3 life: This creature gains indestructible until end of turn."

    squad("{2}")

    staticAbility {
        ability = CantBlock()
    }

    activatedAbility {
        cost = Costs.PayLife(3)
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/0/8/0894d21c-d44c-4c7c-8693-f32dde67b336.jpg?1783920931"
        ruling("2022-10-07", "You may pay the squad cost any number of times. You will get a token that is a copy of that permanent for each time you paid the squad cost.")
        ruling("2022-10-07", "The tokens created by the squad ability aren't \"cast,\" so any abilities that trigger when a spell is cast won't trigger for the copies.")
        ruling("2022-10-07", "If, for some reason, the creature doesn't have the squad ability when it's on the battlefield, the ability won't trigger, even if you've paid the squad cost one or more times.")
        ruling("2022-10-07", "If the spell is countered, the squad ability will not trigger, and no tokens will be created.")
    }
}
