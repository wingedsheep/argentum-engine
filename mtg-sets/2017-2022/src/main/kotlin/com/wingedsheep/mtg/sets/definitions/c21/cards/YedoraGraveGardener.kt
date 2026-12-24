package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YedoraGraveGardener = card("Yedora, Grave Gardener") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Treefolk Druid"
    power = 5
    toughness = 5
    oracleText = "Whenever another nontoken creature you control dies, you may return it to the battlefield face " +
        "down under its owner's control. It's a Forest land. (It has no other types or abilities.)"

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.nontoken().youControl()).dies()
        effect = Effects.Pipeline {
            val dead = gather(CardSource.Entity(EffectTarget.TriggeringEntity))
            val card = filter(dead, GameObjectFilter.Any.currentlyIn(Zone.GRAVEYARD))
            ifNotEmpty(card) {
                run(Effects.May(Effects.Pipeline {
                    move(
                        card, CardDestination.ToZone(Zone.BATTLEFIELD),
                        underOwnersControl = true,
                        faceDown = FaceDownMode.HIDDEN,
                        entersWith = EntersWithCharacteristics(
                            faceDownCardTypes = setOf(CardType.LAND),
                            addedSubtypes = setOf(Subtype.FOREST),
                        ),
                    )
                }, prompt = "Return that card face down as a Forest?"))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Svetlin Velinov"
        flavorText = "\"Even in death, we never stop growing.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/2/320b9678-5bbc-40dd-a508-90a647e95a71.jpg?1783927586"
        ruling("2021-04-16", "The face-down card has no name or colors. Its only type is land, its only subtype is Forest, and its only ability is \"{T}: Add {G}.\"")
        ruling("2021-04-16", "If the face-down card has morph, you can pay its morph cost to turn it face up.")
        ruling("2021-04-16", "If one of these Forests is turned face up, the effect making it a Forest land will expire. The face-up permanent will again have its printed name, type line, mana cost, abilities, and so on.")
    }
}
