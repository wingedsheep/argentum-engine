package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient

val GeodeGolem = card("Geode Golem") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 5
    toughness = 3
    oracleText = "Trample\n" +
        "Whenever this creature deals combat damage to a player, you may cast your commander from the " +
        "command zone without paying its mana cost. (You still pay any additional costs.)"

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Pipeline {
            val commanders = gather(Zone.COMMAND, filter = GameObjectFilter.Any.commander().ownedByYou())
            val spell = chooseSpell(commanders, prompt = "You may cast your commander without paying its mana cost")
            run(Effects.CastFromCollectionWithoutPayingCost(spell))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Yeong-Hao Han"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/05faf1a6-df6b-49fa-bbba-aaf52c39643f.jpg?1783934323"
        ruling("2018-07-13", "Geode Golem's triggered ability triggers even if it's dealt lethal damage at the same time it deals combat damage to a player.")
        ruling("2018-07-13", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2018-07-13", "If you cast a card “without paying its mana cost,” you can't choose to cast it for any alternative costs, such as bestow costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as the commander tax, those must be paid to cast the card.")
        ruling("2018-07-13", "If you wish to cast your commander without paying its mana cost, you must cast it while the triggered ability of Geode Golem is resolving. You can't cast for free it later in the turn. It may be cast at a time you normally wouldn't be able to cast a creature spell, but other restrictions (such as “Cast this card only from your graveyard”) are enforced.")
        ruling("2018-07-13", "Geode Golem's triggered ability triggers even if your commander isn't in the command zone at the time Geode Golem deals combat damage to a player. If your commander finds its way there before the trigger resolves, you can cast it.")
    }
}
