package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Smallpox — {B}{B} Sorcery (Time Spiral #131).
 *
 * Four steps in printed order, each one performed by every player before the next begins:
 * every player loses 1 life at once; every player chooses a card in hand (APNAP) and all are
 * discarded together; every player chooses a creature in APNAP order and all are sacrificed
 * together; then the same for lands.
 */
val Smallpox = card("Smallpox") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Each player loses 1 life, discards a card, sacrifices a creature of their choice, " +
        "then sacrifices a land of their choice."

    spell {
        effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.Each)) then
            Effects.EachPlayerDiscards(1) then
            Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.Each)) then
            Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "131"
        artist = "Janine Johnston"
        flavorText = "\"Great losses often bring only a numb shock. To truly plunge a victim into misery, " +
            "you must overwhelm him with many small sufferings.\"\n—Ratadrabik of Urborg"
        imageUri = "https://cards.scryfall.io/normal/front/1/7/175d5a88-2597-4e85-aed6-7a65c0595fb4.jpg?1783943227"

        ruling(
            "2021-03-19",
            "As Smallpox resolves, first each player loses 1 life at the same time. Next, each player chooses " +
                "a card in hand without revealing it, then all of the cards are discarded at the same time. Then " +
                "starting with the player whose turn it is and proceeding in turn order, each player chooses a " +
                "creature, knowing the choices made before them. All of the creatures are sacrificed at the same " +
                "time, then finally repeat this process for lands."
        )
        ruling(
            "2021-03-19",
            "Any abilities that trigger while Smallpox is resolving will wait to be put onto the stack until " +
                "Smallpox is done resolving."
        )
    }
}
