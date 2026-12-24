package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WasitoraNekoruQueen = card("Wasitora, Nekoru Queen") {
    manaCost = "{2}{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Cat Dragon"
    power = 5
    toughness = 4
    oracleText = "Flying, trample\n" +
        "Whenever Wasitora deals combat damage to a player, that player sacrifices a creature of their " +
        "choice. If the player can't, you create a 3/3 black, red, and green Cat Dragon creature token " +
        "with flying."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ControlledPermanents(
                Player.TriggeringPlayer, GameObjectFilter.Creature, forSacrifice = true,
            ))
            ifNotEmpty(creatures) {
                run(Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer)))
            } orElse {
                run(Effects.CreateToken(
                    power = 3, toughness = 3,
                    colors = setOf(Color.BLACK, Color.RED, Color.GREEN),
                    creatureTypes = setOf("Cat", "Dragon"),
                    keywords = setOf(Keyword.FLYING),
                    imageUri = "https://cards.scryfall.io/normal/front/7/4/748d267d-9c81-4dc0-92b7-eafb7691c6cc.jpg?1783935826",
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Cynthia Sheppard"
        flavorText = "Once a fierce foe, she would become one of Madara's greatest protectors."
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb17f2bf-bd38-40da-a226-65f4c905d9e1.jpg?1783935935"
        ruling("2017-08-25", "If a creature is dealt lethal combat damage at the same time that Wasitora deals combat damage to that creature's controller, that creature will be destroyed before that player chooses a creature to sacrifice.")
    }
}
