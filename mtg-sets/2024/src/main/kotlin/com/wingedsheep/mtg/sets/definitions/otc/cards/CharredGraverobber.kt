package com.wingedsheep.mtg.sets.definitions.otc.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CharredGraverobber = card("Charred Graverobber") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton Mercenary"
    power = 3
    toughness = 1
    oracleText = "When this creature enters, return target outlaw card from your graveyard to your hand.\n" +
        "Escape—{3}{B}{B}, Exile four other cards from your graveyard. (You may cast this card from your " +
        "graveyard for its escape cost.)\n" +
        "This creature escapes with a +1/+1 counter on it."

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter(GameObjectFilter.Any.withAnyOfSubtypes(Subtype.OUTLAW_TYPES).ownedByYou(), zone = Zone.GRAVEYARD))
        effect = Effects.ReturnToHandFromGraveyard(t)
    }

    keywordAbility(KeywordAbility.escape("{3}{B}{B}", Costs.additional.ExileOtherCards(4)))

    replacementEffect(EntersWithCounters(count = 1, selfOnly = true, condition = Conditions.Escaped))

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "19"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bbebce1-88d1-4002-8c28-746b0976d662.jpg?1783911966"
        ruling("2024-04-12", "A card, spell, or permanent is an outlaw if it has the Assassin, Mercenary, Pirate, Rogue, or Warlock creature type. It doesn't matter if it has more than one of those creature types; as long as it has at least one, it's an outlaw.")
        ruling("2024-04-12", "Escape's permission doesn't change when you may cast the spell from your graveyard.")
        ruling("2024-04-12", "If a card has multiple abilities giving you permission to cast it, such as two escape abilities or an escape ability and a flashback ability, you choose which one to apply. The others have no effect.")
        ruling("2024-04-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an escape cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was and no matter whether an alternative cost was paid.")
        ruling("2024-04-12", "If a card with escape is put into your graveyard during your turn, you'll be able to cast it right away if it's legal to do so, before an opponent can take any actions.")
        ruling("2024-04-12", "Once you begin casting a spell with escape, it immediately moves to the stack. Players can't take any other actions until you're done casting the spell.")
        ruling("2024-04-12", "After an escaped spell resolves, it returns to its owner's graveyard if it's not a permanent spell. If it is a permanent spell, it enters the battlefield and will return to its owner's graveyard if it dies later. Perhaps it will escape again—good underworld security is so hard to come by these days.")
        ruling("2024-04-12", "Outlaw is not a creature type. If an effect asks you to choose a creature type, you can't choose outlaw.")
        ruling("2024-04-12", "If you cast a spell with its escape permission, you can't choose to apply any other alternative costs or to cast it without paying its mana cost. If it has any additional costs, you must pay those.")
        ruling("2024-04-12", "If an ability refers to an outlaw or whether a player controls an outlaw, it's referring only to permanents with one or more of the creature types specified above. Notably, it's not referring to any spell or card not on the battlefield. However, other abilities may refer to an \"outlaw spell\" or \"outlaw card\" in a zone other than the battlefield. Those abilities refer to spells and cards with one or more of the specified creature types.")
    }
}
