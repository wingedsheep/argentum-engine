package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.encore
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AmphinMutineer = card("Amphin Mutineer") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Salamander Pirate"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, exile up to one target non-Salamander creature. That creature's " +
        "controller creates a 4/3 blue Salamander Warrior creature token.\n" +
        "Encore {4}{U}{U} ({4}{U}{U}, Exile this card from your graveyard: For each opponent, create a " +
        "token copy that attacks that opponent this turn if able. They gain haste. Sacrifice them at the " +
        "beginning of the next end step. Activate only as a sorcery.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Creature.notSubtype(Subtype.SALAMANDER)), optional = true)
        effect = Effects.Exile(t) then
            Effects.CreateToken(
                power = 4, toughness = 3,
                colors = setOf(Color.BLUE),
                creatureTypes = setOf("Salamander", "Warrior"),
                controller = EffectTarget.TargetController,
                imageUri = "https://cards.scryfall.io/normal/front/4/c/4c0a6832-677f-4226-bd8d-f93eeeffd02d.jpg?1783928590"
            )
    }

    encore("{4}{U}{U}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "55"
        artist = "Nicholas Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/c/7/c7be9d06-3651-47f4-9e44-00ecd4a15e3c.jpg?1783928868"
        ruling("2020-11-10", "Exiling the card with encore is a cost to activate the ability. Once you announce that you're activating it, no player may take actions until you've finished. They can't try to remove the card from your graveyard to stop you from paying the cost.")
        ruling("2020-11-10", "The tokens copy only what's on the original card. Effects that modified that creature when it was previously on the battlefield won't be copied.")
        ruling("2020-11-10", "If the target non-Salamander creature is an illegal target by the time Amphin Mutineer's ability tries to resolve, the ability doesn't resolve. No player creates a Salamander Warrior token.")
        ruling("2020-11-10", "Opponents who have left the game aren't counted when determining how many tokens to create.")
        ruling("2020-11-10", "If one of the tokens can't attack for any reason (such as being tapped), then it doesn't attack. If there's a cost associated with having it attack, you aren't forced to pay that cost, so it doesn't have to attack in that case either.")
        ruling("2020-11-10", "If one of the tokens somehow is under another player's control as the delayed triggered ability resolves, you can't sacrifice that token. It remains on the battlefield indefinitely, even if you regain control of it later.")
        ruling("2020-11-10", "Each token must attack the appropriate player if able.")
        ruling("2023-07-28", "If an effect stops a token from attacking a specific player, that token can attack any player, planeswalker, or battle, or not attack at all. If the effect stops the token from attacking a specific player unless a cost is paid, you don't have to pay that cost unless you want to attack that player.")
    }
}
