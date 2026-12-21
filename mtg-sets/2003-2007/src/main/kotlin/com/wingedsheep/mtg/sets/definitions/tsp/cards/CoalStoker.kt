package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

/**
 * Coal Stoker — Time Spiral #150
 * {3}{R} · Creature — Elemental · 3/3 · Common
 *
 * When this creature enters, if you cast it from your hand, add {R}{R}{R}.
 *
 * The intervening-if is [Conditions.YouCastIt] with [Zone.HAND] (the same clause as Reiver Demon), so
 * a reanimated, blinked or token copy of it adds nothing. The mana comes from a triggered ability, not
 * a mana ability: it uses the stack and can be responded to.
 */
val CoalStoker = card("Coal Stoker") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Elemental"
    oracleText = "When this creature enters, if you cast it from your hand, add {R}{R}{R}."
    power = 3
    toughness = 3

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt(Zone.HAND)
        effect = Effects.AddMana(Color.RED, 3)
        description = "When this creature enters, if you cast it from your hand, add {R}{R}{R}."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "150"
        artist = "Mark Zug"
        flavorText = "\"The day is mine! I sent three such creatures against my foe, then watched as my magefire popped her soldiers like overripe spleenfruits.\"\n—Dobruk the Unstable, pyromancer"
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a6bdc34-1ef6-4de3-a9a9-b5dd503e02c0.jpg?1783943223"
        ruling(
            "2022-12-08",
            "If a nontoken creature enters the battlefield as a copy of this creature, the copy's " +
                "enters-the-battlefield ability will still trigger as long as you cast the spell that became " +
                "that nontoken creature from your hand."
        )
        ruling(
            "2022-12-08",
            "If a token is created that's a copy of Coal Stoker, the token wasn't cast, and Coal Stoker's " +
                "ability won't trigger. Similarly, if an effect copies Coal Stoker while it's on the stack, the " +
                "copy becomes a token, but the copy was created on the stack and not cast from your hand, so the " +
                "ability won't trigger in that case either."
        )
        ruling(
            "2022-12-08",
            "Coal Stoker's ability isn't a mana ability. It uses the stack and can be responded to."
        )
    }
}
