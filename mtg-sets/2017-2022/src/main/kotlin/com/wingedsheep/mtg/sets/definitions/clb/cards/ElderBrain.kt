package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElderBrain = card("Elder Brain") {
    manaCost = "{5}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 6
    toughness = 6
    oracleText = "Menace\n" +
        "Whenever this creature attacks a player, exile all cards from that player's hand, then they draw " +
        "that many cards. You may play lands and cast spells from among the exiled cards for as long as " +
        "they remain exiled. If you cast a spell this way, you may spend mana as though it were mana of " +
        "any color to cast it."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks(setOf(AttackPredicate.DefenderIsPlayer))
        effect = Effects.Pipeline {
            val cards = moveTracked(gather(Zone.HAND, Player.DefendingPlayer), CardDestination.ToZone(Zone.EXILE))
            run(Effects.DrawCards(cards.count, EffectTarget.PlayerRef(Player.DefendingPlayer)))
            run(Effects.GrantMayPlayFromExile(cards, MayPlayExpiry.Permanent, withAnyManaColor = true))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "125"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/b/8/b82a13bf-da32-4c12-a9dd-271d8ca45c21.jpg?1783922764"
        ruling("2022-06-10", "The cards are exiled face up.")
    }
}
