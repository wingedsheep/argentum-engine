package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmarethTheLustrous = card("Amareth, the Lustrous") {
    manaCost = "{3}{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Legendary Creature — Dragon"
    power = 6
    toughness = 6
    oracleText = "Flying\n" +
        "Whenever another permanent you control enters, look at the top card of your library. If it shares " +
        "a card type with that permanent, you may reveal that card and put it into your hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Permanent.youControl()).enters()
        effect = Effects.Pipeline {
            val card = gather(CardSource.TopOfLibrary(1))
            val chosen = chooseUpTo(
                1,
                from = card,
                filter = GameObjectFilter.Any.sharingCardTypeWith(EffectTarget.TriggeringEntity),
                prompt = "Reveal that card and put it into your hand?",
            )
            toHand(chosen, revealed = true)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "266"
        artist = "Lie Setiawan"
        flavorText = "\"Come closer, dear, and let me see that bauble. I've got a match for it somewhere...\""
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2fbea010-de77-468e-be39-1717070c9303.jpg?1783928779"
        ruling("2020-11-10", "Card types that can appear on permanents and cards in a library include artifact, creature, enchantment, land, planeswalker. Instant and sorcery are card types, but they can't appear on permanents. Legendary, basic, and snow are supertypes, not card types; Dragon and Pirate are subtypes, not card types.")
    }
}
