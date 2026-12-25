package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheDayOfTheDoctor = card("The Day of the Doctor") {
    manaCost = "{3}{R}{W}"
    colorIdentity = "WR"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after IV.)\n" +
        "I, II, III — Exile cards from the top of your library until you exile a legendary card. You may " +
        "play that card for as long as this Saga remains on the battlefield. Put the rest of those exiled " +
        "cards on the bottom of your library in a random order.\n" +
        "IV — Choose up to three Doctors. You may exile all other creatures. If you do, this Saga deals 13 " +
        "damage to you."

    sagaChapter(1) {
        effect = Effects.Pipeline {
            val (legendary, seen) = gatherUntilMatch(GameObjectFilter.Any.legendary())
            exile(seen)
            run(Effects.GrantMayPlayFromExile(legendary, MayPlayExpiry.WhileSourceOnBattlefield("this Saga")))
            toLibraryBottom(exclude(seen, legendary), order = CardOrder.Random)
        }
    }

    sagaChapter(2) {
        effect = Effects.Pipeline {
            val (legendary, seen) = gatherUntilMatch(GameObjectFilter.Any.legendary())
            exile(seen)
            run(Effects.GrantMayPlayFromExile(legendary, MayPlayExpiry.WhileSourceOnBattlefield("this Saga")))
            toLibraryBottom(exclude(seen, legendary), order = CardOrder.Random)
        }
    }

    sagaChapter(3) {
        effect = Effects.Pipeline {
            val (legendary, seen) = gatherUntilMatch(GameObjectFilter.Any.legendary())
            exile(seen)
            run(Effects.GrantMayPlayFromExile(legendary, MayPlayExpiry.WhileSourceOnBattlefield("this Saga")))
            toLibraryBottom(exclude(seen, legendary), order = CardOrder.Random)
        }
    }

    sagaChapter(4) {
        effect = Effects.Pipeline {
            val creatures = gather(GameObjectFilter.Creature)
            val doctors = chooseUpTo(3, creatures, filter = GameObjectFilter.Creature.withSubtype("Doctor"), useTargetingUI = true)
            run(Effects.May(Effects.Pipeline {
                exile(exclude(creatures, doctors))
                run(Effects.DealDamage(13, EffectTarget.Controller))
            }))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "121"
        artist = "Eddie Schillo"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/9767f42c-df04-4426-929a-87e51aa2b8a5.jpg?1783914637"
        ruling("2023-10-13", "As the last chapter ability resolves, you may choose to exile all other creatures even if you didn't choose any Doctors. In that case, all creatures are exiled.")
    }
}
