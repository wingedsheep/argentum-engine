package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheForetoldSoldier = card("The Foretold Soldier") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Alien Zombie Soldier"
    power = 6
    toughness = 6
    oracleText = "This creature must be blocked if able.\n" +
        "This creature can't be blocked by more than one creature.\n" +
        "Whenever this creature deals damage, exile it face down. It becomes foretold.\n" +
        "Foretell {1}{G} (During your turn, you may pay {2} and exile this card from your hand face down. " +
        "Cast it on a later turn for its foretell cost.)"

    staticAbility {
        ability = MustBeBlocked()
    }

    flags(AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE)

    triggeredAbility {
        trigger = Triggers.self.dealsDamage()
        effect = MoveToZoneEffect(EffectTarget.Self, Zone.EXILE, foretellCost = ManaCost.parse("{1}{G}"))
    }

    keywordAbility(KeywordAbility.foretell("{1}{G}"))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Fajareka Setiawan"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/93391c14-a22c-4223-a980-5f98350c6a99.jpg?1783914644"
        ruling("2023-10-13", "If a card is a copy of The Foretold Soldier on the battlefield, it can be exiled by the triggered ability and will become foretold. However, it may only be cast this way if it has a foretell cost in exile.")
        ruling("2023-10-13", "Because exiling a card with foretell from your hand is a special action, you can do so any time you have priority during your turn, including in response to spells and abilities. Once you announce you're taking the action, no other player can respond by trying to remove the card from your hand.")
        ruling("2023-10-13", "Regardless of who controlled The Foretold Soldier and exiled it with its triggered ability, only its owner may cast it from exile this way.")
        ruling("2023-10-13", "Casting a foretold card from exile follows the timing rules for that card. If you foretell an instant card, you can cast it as soon as the next player's turn. In most cases, if you foretell a card that isn't an instant (like The Foretold Soldier), you'll have to wait until your next turn to cast it.")
    }
}
